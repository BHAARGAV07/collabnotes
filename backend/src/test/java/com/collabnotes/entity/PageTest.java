package com.collabnotes.entity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.persistence.Version;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PageTest {
    @Test
    void pageStoresJsonDocumentAndInitialHierarchyMetadata() {
        User creator = new User("Creator", "creator@example.com", "hash");
        Workspace workspace = new Workspace("Workspace", null, creator);
        ObjectNode content = new ObjectMapper().createObjectNode().put("type", "doc");

        Page page = new Page(workspace, null, "Root page", content, creator, 0);

        assertThat(page.getId()).isNotNull();
        assertThat(page.getWorkspace()).isSameAs(workspace);
        assertThat(page.getParentId()).isNull();
        assertThat(page.getContent()).isSameAs(content);
        assertThat(page.getPosition()).isZero();
        assertThat(page.getVersion()).isZero();
    }

    @Test
    void pageContentAndVersionUseHibernateJsonAndVersionAnnotations() throws Exception {
        var contentField = Page.class.getDeclaredField("content");
        var versionField = Page.class.getDeclaredField("version");

        assertThat(contentField.getAnnotation(JdbcTypeCode.class).value()).isEqualTo(org.hibernate.type.SqlTypes.JSON);
        assertThat(versionField.getAnnotation(Version.class)).isNotNull();
    }

    @Test
    void moveUpdatesParentAndSiblingPositionWithoutChangingWorkspace() {
        User creator = new User("Creator", "creator@example.com", "hash");
        Workspace workspace = new Workspace("Workspace", null, creator);
        UUID parentId = UUID.randomUUID();
        ObjectNode content = new ObjectMapper().createObjectNode().put("type", "doc");
        Page page = new Page(workspace, null, "Page", content, creator, 0);

        page.move(parentId, 2);

        assertThat(page.getParentId()).isEqualTo(parentId);
        assertThat(page.getPosition()).isEqualTo(2);
        assertThat(page.getWorkspace()).isSameAs(workspace);
    }
}
