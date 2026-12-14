package com.collabnotes.service;

import com.collabnotes.exception.BadRequestException;
import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class TiptapDocumentValidator {
    private static final Set<String> BLOCK_NODES = Set.of(
            "paragraph", "heading", "bulletList", "orderedList", "blockquote", "codeBlock", "horizontalRule");
    private static final Set<String> INLINE_NODES = Set.of("text", "hardBreak");
    private static final Set<String> MARKS = Set.of("bold", "italic", "underline", "strike", "code", "link");

    public void validate(JsonNode document) {
        if (document == null || !document.isObject()) {
            reject("Content must be a JSON object");
        }
        validateNode(document, "doc", false);
    }

    private void validateNode(JsonNode node, String expectedType, boolean inlineContext) {
        requireObject(node, "Each document node must be an object");
        String type = requiredText(node, "type");
        if (expectedType != null && !expectedType.equals(type)) {
            reject("Expected node type " + expectedType);
        }
        switch (type) {
            case "doc" -> validateDoc(node);
            case "paragraph" -> validateInlineContainer(node, "paragraph");
            case "heading" -> validateHeading(node);
            case "bulletList" -> validateList(node, "bulletList");
            case "orderedList" -> validateList(node, "orderedList");
            case "listItem" -> validateListItem(node);
            case "blockquote" -> validateBlockquote(node);
            case "codeBlock" -> validateCodeBlock(node);
            case "horizontalRule" -> validateLeaf(node, "horizontalRule");
            case "hardBreak" -> validateLeaf(node, "hardBreak");
            case "text" -> validateText(node, inlineContext);
            default -> reject("Unsupported Tiptap node type: " + type);
        }
    }

    private void validateDoc(JsonNode node) {
        requireOnlyKeys(node, "type", "content");
        validateChildren(node, false, false, "doc");
    }

    private void validateHeading(JsonNode node) {
        requireOnlyKeys(node, "type", "attrs", "content");
        JsonNode attrs = requiredObject(node, "attrs");
        requireOnlyKeys(attrs, "level");
        int level = requiredInt(attrs, "level");
        if (level < 1 || level > 3) reject("Heading level must be between 1 and 3");
        validateChildren(node, true, true, "heading");
    }

    private void validateInlineContainer(JsonNode node, String type) {
        requireOnlyKeys(node, "type", "content");
        validateChildren(node, true, true, type);
    }

    private void validateList(JsonNode node, String type) {
        if ("bulletList".equals(type)) {
            requireOnlyKeys(node, "type", "content");
        } else {
            requireOnlyKeys(node, "type", "attrs", "content");
            if (node.has("attrs")) {
                JsonNode attrs = requiredObject(node, "attrs");
                requireOnlyKeys(attrs, "order");
                if (requiredInt(attrs, "order") < 1) reject("Ordered list order must be positive");
            }
        }
        JsonNode children = requiredArray(node, "content");
        if (children.isEmpty()) reject(type + " must contain at least one list item");
        for (JsonNode child : children) validateNode(child, "listItem", false);
    }

    private void validateListItem(JsonNode node) {
        requireOnlyKeys(node, "type", "content");
        JsonNode children = requiredArray(node, "content");
        if (children.isEmpty()) reject("List items must contain block content");
        for (JsonNode child : children) {
            String type = requiredText(child, "type");
            if (!BLOCK_NODES.contains(type) || "bulletList".equals(type) || "orderedList".equals(type)) {
                reject("List items contain an unsupported block");
            }
            validateNode(child, type, false);
        }
    }

    private void validateBlockquote(JsonNode node) {
        requireOnlyKeys(node, "type", "content");
        JsonNode children = requiredArray(node, "content");
        if (children.isEmpty()) reject("Blockquotes must contain block content");
        for (JsonNode child : children) {
            String type = requiredText(child, "type");
            if (!BLOCK_NODES.contains(type) || "blockquote".equals(type)) reject("Invalid blockquote content");
            validateNode(child, type, false);
        }
    }

    private void validateCodeBlock(JsonNode node) {
        requireOnlyKeys(node, "type", "attrs", "content");
        if (node.has("attrs")) {
            JsonNode attrs = requiredObject(node, "attrs");
            requireOnlyKeys(attrs, "language");
            if (!attrs.get("language").isNull() && !attrs.get("language").isTextual()) reject("Invalid code block language");
        }
        JsonNode children = node.get("content");
        if (children != null) {
            if (!children.isArray()) reject("Code block content must be an array");
            for (JsonNode child : children) validateText(child, false);
        }
    }

    private void validateLeaf(JsonNode node, String type) {
        requireOnlyKeys(node, "type");
        if (node.has("content")) reject(type + " cannot contain children");
    }

    private void validateText(JsonNode node, boolean inlineContext) {
        requireOnlyKeys(node, "type", "text", "marks");
        if (!"text".equals(requiredText(node, "type")) || !inlineContext && node.has("marks")) {
            if (!inlineContext) reject("Text is only valid inside inline content");
        }
        String text = requiredText(node, "text");
        if (text.isEmpty()) reject("Text nodes must not be empty");
        if (node.has("marks")) validateMarks(node.get("marks"));
    }

    private void validateChildren(JsonNode node, boolean inline, boolean optional, String owner) {
        JsonNode children = node.get("content");
        if (children == null && optional) return;
        if (children == null || !children.isArray()) reject(owner + " content must be an array");
        for (JsonNode child : children) {
            String type = requiredText(child, "type");
            if (inline) {
                if (!INLINE_NODES.contains(type)) reject("Invalid inline content in " + owner);
                validateNode(child, type, true);
            } else {
                if (!BLOCK_NODES.contains(type)) reject("Invalid block content in " + owner);
                validateNode(child, type, false);
            }
        }
    }

    private void validateMarks(JsonNode marks) {
        if (!marks.isArray()) reject("Marks must be an array");
        Set<String> seen = new HashSet<>();
        for (JsonNode mark : marks) {
            requireObject(mark, "Each mark must be an object");
            String type = requiredText(mark, "type");
            if (!MARKS.contains(type) || !seen.add(type)) reject("Unsupported or duplicate mark: " + type);
            if ("link".equals(type)) validateLink(mark);
            else requireOnlyKeys(mark, "type");
        }
    }

    private void validateLink(JsonNode mark) {
        requireOnlyKeys(mark, "type", "attrs");
        JsonNode attrs = requiredObject(mark, "attrs");
        requireOnlyKeys(attrs, "href", "target");
        String href = requiredText(attrs, "href");
        try {
            URI uri = new URI(href);
            if (!Set.of("http", "https").contains(uri.getScheme()) || uri.getHost() == null || uri.getHost().isBlank()) {
                reject("Links must use a valid http or https URL");
            }
        } catch (URISyntaxException exception) {
            reject("Links must use a valid URL");
        }
        if (attrs.has("target") && !attrs.get("target").isNull()
                && (!attrs.get("target").isTextual() || !"_blank".equals(attrs.get("target").asText()))) {
            reject("Unsupported link target");
        }
    }

    private void requireObject(JsonNode node, String message) {
        if (node == null || !node.isObject()) reject(message);
    }

    private JsonNode requiredObject(JsonNode node, String name) {
        JsonNode value = node.get(name);
        if (value == null || !value.isObject()) reject(name + " must be an object");
        return value;
    }

    private JsonNode requiredArray(JsonNode node, String name) {
        JsonNode value = node.get(name);
        if (value == null || !value.isArray()) reject(name + " must be an array");
        return value;
    }

    private String requiredText(JsonNode node, String name) {
        JsonNode value = node.get(name);
        if (value == null || !value.isTextual()) reject(name + " must be text");
        return value.asText();
    }

    private int requiredInt(JsonNode node, String name) {
        JsonNode value = node.get(name);
        if (value == null || !value.isIntegralNumber()) reject(name + " must be an integer");
        return value.asInt();
    }

    private void requireOnlyKeys(JsonNode node, String... allowed) {
        Set<String> allowedSet = Set.of(allowed);
        Iterator<String> fields = node.fieldNames();
        while (fields.hasNext()) {
            if (!allowedSet.contains(fields.next())) reject("Unsupported editor attribute");
        }
    }

    private void reject(String message) {
        throw new BadRequestException(message);
    }
}
