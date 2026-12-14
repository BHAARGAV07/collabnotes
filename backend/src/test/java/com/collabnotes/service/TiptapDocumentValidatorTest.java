package com.collabnotes.service;

import com.collabnotes.exception.BadRequestException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class TiptapDocumentValidatorTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final TiptapDocumentValidator validator = new TiptapDocumentValidator();

    @Test
    void acceptsSupportedDocumentStructuresAndMarks() throws Exception {
        JsonNode document = mapper.readTree("""
                {
                  "type":"doc","content":[
                    {"type":"heading","attrs":{"level":1},"content":[{"type":"text","text":"Title","marks":[{"type":"bold"}]}]},
                    {"type":"paragraph","content":[{"type":"text","text":"Text","marks":[{"type":"italic"},{"type":"underline"},{"type":"strike"},{"type":"code"},{"type":"link","attrs":{"href":"https://example.com","target":null}}]},{"type":"hardBreak"}]},
                    {"type":"bulletList","content":[{"type":"listItem","content":[{"type":"paragraph","content":[{"type":"text","text":"Item"}]}]}]},
                    {"type":"orderedList","attrs":{"order":1},"content":[{"type":"listItem","content":[{"type":"paragraph"}]}]},
                    {"type":"blockquote","content":[{"type":"paragraph","content":[{"type":"text","text":"Quote"}]}]},
                    {"type":"codeBlock","content":[{"type":"text","text":"const value = 1;"}]},
                    {"type":"horizontalRule"}
                  ]
                }
                """);

        assertThatCode(() -> validator.validate(document)).doesNotThrowAnyException();
    }

    @Test
    void rejectsUnsupportedNodesAndMarks() throws Exception {
        JsonNode document = mapper.readTree("""
                {"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"x","marks":[{"type":"highlight"}]}]}]}
                """);

        assertThatThrownBy(() -> validator.validate(document)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void rejectsInvalidHeadingAndLinkScheme() throws Exception {
        JsonNode heading = mapper.readTree("""
                {"type":"doc","content":[{"type":"heading","attrs":{"level":4}}]}
                """);
        JsonNode link = mapper.readTree("""
                {"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"x","marks":[{"type":"link","attrs":{"href":"javascript:alert(1)"}}]}]}]}
                """);

        assertThatThrownBy(() -> validator.validate(heading)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> validator.validate(link)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void rejectsUnexpectedAttributesAndEmptyText() throws Exception {
        JsonNode unexpected = mapper.readTree("""
                {"type":"doc","content":[{"type":"paragraph","attrs":{"style":"bad"}}]}
                """);
        JsonNode emptyText = mapper.readTree("""
                {"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":""}]}]}
                """);

        assertThatThrownBy(() -> validator.validate(unexpected)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> validator.validate(emptyText)).isInstanceOf(BadRequestException.class);
    }
}
