package com.newmark.ehts.service;

import com.newmark.ehts.config.AppProperties;
import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.*;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;
import java.util.function.Predicate;

@Service
public class TicketService {
	private final TicketRepository tickets; private final TicketCommentRepository comments; private final TicketHistoryRepository history;
	private final TicketAttachmentRepository attachments; private final TicketFollowerRepository followers; private final DepartmentRepository departments;
	private final UserRepository users; private final TicketSlaClockRepository clocks; private final CurrentUser current; private final AppProperties properties;
	public TicketService(TicketRepository tickets,TicketCommentRepository comments,TicketHistoryRepository history,TicketAttachmentRepository attachments,
			TicketFollowerRepository followers,DepartmentRepository departments,UserRepository users,TicketSlaClockRepository clocks,CurrentUser current,AppProperties properties){
		this.tickets=tickets;this.comments=comments;this.history=history;this.attachments=attachments;this.followers=followers;this.departments=departments;this.users=users;this.clocks=clocks;this.current=current;this.properties=properties;
	}
	@Transactional public Map<String,Object> create(String subject,String description,AppEnums.TicketPriority priority,AppEnums.TicketVisibility visibility,UUID department,UUID category,UUID subCategory){
		var requester=users.findById(current.id()).orElseThrow();departments.findById(department).orElseThrow();var t=new Entities.Ticket();t.setOrganizationId(requester.getOrganizationId());t.setTicketNumber("HD-"+Instant.now().toEpochMilli());t.setSubject(subject);t.setDescription(description);t.setPriority(priority);t.setVisibility(visibility);t.setSource(AppEnums.TicketSource.Portal);t.setRequesterId(requester.getId());t.setRequesterRoleTierAtCreation(requester.getRequesterRoleTier());t.setAssignedDepartmentId(department);t.setCategoryId(category);t.setSubCategoryId(subCategory);t.setCreatedBy(requester.getId());return detail(tickets.save(t));}
	public Map<String,Object> get(UUID id){return detail(require(id));}
	public DtoModels.PagedResultDto<Map<String,Object>> my(int skip,int take){UUID me=current.id();return list(t->t.getRequesterId().equals(me),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> following(int skip,int take){UUID me=current.id();Set<UUID> ids=followers.findAll().stream().filter(f->f.getUserId().equals(me)).map(Entities.TicketFollower::getTicketId).collect(java.util.stream.Collectors.toSet());return list(t->ids.contains(t.getId()),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> all(int skip,int take,UUID dept,AppEnums.TicketStatus status){return list(t->(dept==null||dept.equals(t.getAssignedDepartmentId()))&&(status==null||status==t.getStatus()),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> unassigned(int skip,int take,UUID dept){return list(t->t.getAssignedToUserId()==null&&(dept==null||dept.equals(t.getAssignedDepartmentId())),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> mineQueue(int skip,int take){UUID me=current.id();return list(t->me.equals(t.getAssignedToUserId()),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> departmentQueue(UUID dept,int skip,int take){return list(t->dept.equals(t.getAssignedDepartmentId()),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> open(int skip,int take){return list(t->t.getStatus().isActive(),skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> resolved(int skip,int take){return list(t->t.getStatus()==AppEnums.TicketStatus.Resolved||t.getStatus()==AppEnums.TicketStatus.Closed,skip,take);}
	public DtoModels.PagedResultDto<Map<String,Object>> sla(boolean breached,int skip,int take){Set<UUID> ids=clocks.findAll().stream().filter(c->c.isBreached()==breached).map(Entities.TicketSlaClock::getTicketId).collect(java.util.stream.Collectors.toSet());return list(t->ids.contains(t.getId()),skip,take);}
	public Map<String,Object> summary(){UUID me=current.id();long total=tickets.findAll().stream().filter(t->t.getRequesterId().equals(me)).count(),active=tickets.findAll().stream().filter(t->t.getRequesterId().equals(me)&&t.getStatus().isActive()).count();return Map.of("total",total,"active",active,"resolved",total-active);}
	public Map<String,Object> queueSummary(){var all=tickets.findAll();return Map.of("unassigned",all.stream().filter(t->t.getAssignedToUserId()==null).count(),"mine",all.stream().filter(t->current.id().equals(t.getAssignedToUserId())).count(),"open",all.stream().filter(t->t.getStatus().isActive()).count());}
	@Transactional public Map<String,Object> update(UUID id,String subject,String description,AppEnums.TicketPriority priority,AppEnums.TicketVisibility visibility,UUID category,UUID subCategory){var t=require(id);t.setSubject(subject);t.setDescription(description);t.setPriority(priority);t.setVisibility(visibility);t.setCategoryId(category);t.setSubCategoryId(subCategory);t.touch(current.id());return detail(tickets.save(t));}
	@Transactional public Map<String,Object> status(UUID id,AppEnums.TicketStatus status,String notes){var t=require(id);var old=t.getStatus();t.setStatus(status);t.setResolutionNotes(notes);if(status==AppEnums.TicketStatus.Resolved){t.setResolvedAt(Instant.now());t.setResolvedByUserId(current.id());}if(status==AppEnums.TicketStatus.Closed){t.setClosedAt(Instant.now());t.setClosedByUserId(current.id());}t.touch(current.id());record(t,"Status",old.name(),status.name());return detail(tickets.save(t));}
	@Transactional public Map<String,Object> assign(UUID id,UUID user,String reason){users.findById(user).orElseThrow();var t=require(id);UUID old=t.getAssignedToUserId();t.setAssignedToUserId(user);t.touch(current.id());record(t,"AssignedToUserId",String.valueOf(old),user.toString());return detail(tickets.save(t));}
	@Transactional public Map<String,Object> transfer(UUID id,UUID dept,UUID category,UUID subCategory){departments.findById(dept).orElseThrow();var t=require(id);t.setAssignedDepartmentId(dept);t.setAssignedToUserId(null);t.setCategoryId(category);t.setSubCategoryId(subCategory);t.touch(current.id());return detail(tickets.save(t));}
	@Transactional public Map<String,Object> unassign(UUID id){var t=require(id);t.setAssignedToUserId(null);t.touch(current.id());return detail(tickets.save(t));}
	@Transactional public Map<String,Object> comment(UUID id,String body,AppEnums.CommentType type){var t=require(id);var c=new Entities.TicketComment();c.setOrganizationId(t.getOrganizationId());c.setTicketId(id);c.setBody(body);c.setCommentType(type);c.setAuthorUserId(current.id());c.setFromRequester(t.getRequesterId().equals(current.id()));c.setCreatedBy(current.id());return EntityViews.of(comments.save(c));}
	public DtoModels.PagedResultDto<Map<String,Object>> history(UUID id,int skip,int take){require(id);return page(history.findAll().stream().filter(h->h.getTicketId().equals(id)).map(EntityViews::of).toList(),skip,take);}
	@Transactional public Map<String,Object> follow(UUID id){var t=require(id);var existing=followers.findAll().stream().filter(f->f.getTicketId().equals(id)&&f.getUserId().equals(current.id())).findFirst();if(existing.isPresent())return EntityViews.of(existing.get());var f=new Entities.TicketFollower();f.setOrganizationId(t.getOrganizationId());f.setTicketId(id);f.setUserId(current.id());f.setCreatedBy(current.id());return EntityViews.of(followers.save(f));}
	@Transactional public void unfollow(UUID id){require(id);followers.findAll().stream().filter(f->f.getTicketId().equals(id)&&f.getUserId().equals(current.id())).forEach(f->{f.softDelete(current.id());followers.save(f);});}
	public List<Map<String,Object>> followers(UUID id){require(id);return followers.findAll().stream().filter(f->f.getTicketId().equals(id)).map(EntityViews::of).toList();}
	@Transactional public Map<String,Object> attachment(UUID id,String name,String type,long size){var t=require(id);var a=new Entities.TicketAttachment();a.setOrganizationId(t.getOrganizationId());a.setTicketId(id);a.setFileName(name);a.setContentType(type);a.setFileSizeBytes(size);a.setStoragePath("stub://"+id+"/"+UUID.randomUUID());a.setUploadedByUserId(current.id());a.setCreatedBy(current.id());return EntityViews.of(attachments.save(a));}
	public List<Map<String,Object>> attachments(UUID id){require(id);return attachments.findAll().stream().filter(a->a.getTicketId().equals(id)).map(EntityViews::of).toList();}
	public Map<String,Object> attachment(UUID id,UUID attachment){require(id);var a=attachments.findById(attachment).orElseThrow();if(!a.getTicketId().equals(id))throw new NoSuchElementException();return EntityViews.of(a);}
	@Transactional public void deleteAttachment(UUID id,UUID attachment){require(id);var a=attachments.findById(attachment).orElseThrow();if(!a.getTicketId().equals(id))throw new NoSuchElementException();attachments.delete(a);}
	public Map<String,Object> duplicates(String subject,String description,UUID dept){if(!properties.ai().duplicateTicketDetectionEnabled())return Map.of("enabled",false,"similarTickets",List.of());Set<String> words=new HashSet<>(List.of((subject+" "+description).toLowerCase().split("\\W+")));var similar=tickets.findAll().stream().filter(t->dept==null||dept.equals(t.getAssignedDepartmentId())).map(t->Map.entry(t,Arrays.stream((t.getSubject()+" "+t.getDescription()).toLowerCase().split("\\W+")).filter(words::contains).count())).filter(e->e.getValue()>0).sorted(Map.Entry.<Entities.Ticket,Long>comparingByValue().reversed()).limit(5).map(e->{var m=EntityViews.of(e.getKey());m.put("confidencePercent",Math.min(100,e.getValue()*20));return m;}).toList();return Map.of("enabled",true,"similarTickets",similar);}
	private void record(Entities.Ticket t,String field,String old,String value){var h=new Entities.TicketHistory();h.setOrganizationId(t.getOrganizationId());h.setTicketId(t.getId());h.setFieldName(field);h.setOldValue(old);h.setNewValue(value);h.setChangedByUserId(current.id());h.setCreatedBy(current.id());history.save(h);}
	private Entities.Ticket require(UUID id){return tickets.findById(id).orElseThrow(()->new NoSuchElementException("Ticket not found."));}
	private Map<String,Object> detail(Entities.Ticket t){
		var m = summary(t);
		m.put("comments", comments.findAll().stream().filter(c -> c.getTicketId().equals(t.getId())).map(EntityViews::of).toList());
		m.put("attachments", attachments(t.getId()));
		return m;
	}
	private DtoModels.PagedResultDto<Map<String,Object>> list(Predicate<Entities.Ticket> filter,int skip,int take){
		return page(tickets.findAll().stream().filter(filter).sorted(Comparator.comparing(Entities.Ticket::getCreatedAt).reversed()).map(this::summary).toList(),skip,take);
	}
	private Map<String,Object> summary(Entities.Ticket t){
		Map<String,Object> m = EntityViews.of(t);
		m.put("assignedDepartment", departments.findById(t.getAssignedDepartmentId())
				.map(d -> new DtoModels.DeptRefDto(d.getId(), d.getName(), DtoModels.EnumDetailDto.of(d.getCode())))
				.orElse(new DtoModels.DeptRefDto(t.getAssignedDepartmentId(), "Unknown", null)));
		m.put("requester", users.findById(t.getRequesterId())
				.map(u -> new DtoModels.UserRefDto(u.getId(), u.getEmail(), u.getDisplayName()))
				.orElse(null));
		m.put("assignedTo", t.getAssignedToUserId() == null ? null : users.findById(t.getAssignedToUserId())
				.map(u -> new DtoModels.UserRefDto(u.getId(), u.getEmail(), u.getDisplayName()))
				.orElse(null));
		return m;
	}
	private <T> DtoModels.PagedResultDto<T> page(List<T> all,int skip,int take){int from=Math.min(Math.max(skip,0),all.size()),to=Math.min(from+Math.clamp(take,1,100),all.size());return DtoModels.PagedResultDto.of(all.subList(from,to),all.size(),skip,take);}
}
