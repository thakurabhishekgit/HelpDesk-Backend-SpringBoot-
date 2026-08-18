package com.newmark.ehts.realtime;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

final class SignalRProtocol {
	static final char RECORD_SEPARATOR = '\u001e';
	static final int TYPE_INVOCATION = 1;
	static final int TYPE_COMPLETION = 3;
	static final int TYPE_PING = 6;
	static final int TYPE_CLOSE = 7;

	private SignalRProtocol() {}

	static String withRecordSeparator(String json) {
		return json + RECORD_SEPARATOR;
	}

	static List<String> splitFrames(String payload) {
		List<String> frames = new ArrayList<>();
		int start = 0;
		for (int i = 0; i < payload.length(); i++) {
			if (payload.charAt(i) == RECORD_SEPARATOR) {
				String frame = payload.substring(start, i).trim();
				if (!frame.isEmpty()) {
					frames.add(frame);
				}
				start = i + 1;
			}
		}
		String tail = payload.substring(start).trim();
		if (!tail.isEmpty()) {
			frames.add(tail);
		}
		return frames;
	}

	static String handshakeOk() {
		return withRecordSeparator("{}");
	}

	static String handshakeError(String error) throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode node = mapper.createObjectNode();
		node.put("error", error);
		return withRecordSeparator(mapper.writeValueAsString(node));
	}

	static String ping(ObjectMapper mapper) throws Exception {
		ObjectNode node = mapper.createObjectNode();
		node.put("type", TYPE_PING);
		return withRecordSeparator(mapper.writeValueAsString(node));
	}

	static String completion(ObjectMapper mapper, String invocationId) throws Exception {
		ObjectNode node = mapper.createObjectNode();
		node.put("type", TYPE_COMPLETION);
		node.put("invocationId", invocationId);
		return withRecordSeparator(mapper.writeValueAsString(node));
	}

	static String completionError(ObjectMapper mapper, String invocationId, String error) throws Exception {
		ObjectNode node = mapper.createObjectNode();
		node.put("type", TYPE_COMPLETION);
		node.put("invocationId", invocationId);
		node.put("error", error);
		return withRecordSeparator(mapper.writeValueAsString(node));
	}

	static String clientInvocation(ObjectMapper mapper, String target, Object argument) throws Exception {
		ObjectNode node = mapper.createObjectNode();
		node.put("type", TYPE_INVOCATION);
		node.put("target", target);
		ArrayNode args = node.putArray("arguments");
		args.add(mapper.valueToTree(argument));
		return withRecordSeparator(mapper.writeValueAsString(node));
	}

	static boolean isHandshake(JsonNode node) {
		return node != null && node.has("protocol") && !node.has("type");
	}
}
