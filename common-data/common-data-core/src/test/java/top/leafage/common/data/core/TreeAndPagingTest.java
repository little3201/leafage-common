/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.leafage.common.data.core;

import org.junit.jupiter.api.Test;
import top.leafage.common.data.core.converter.ModelToTreeNodeConverter;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TreeAndPagingTest {

    @Test
    void buildsTreeAndConvertsExpandedProperties() {
        List<TreeNode<Long>> roots = ModelToTreeNodeConverter.toTree(List.of(
                new Node(1L, "root", null, "one"), new Node(2L, "child", 1L, "two")), Set.of("code"));

        assertEquals(1, roots.size());
        assertEquals("one", roots.getFirst().getMeta().get("code"));
        assertEquals(2L, roots.getFirst().getChildren().getFirst().getId());
    }

    @Test
    void handlesMissingPropertiesAndValidatesInput() {
        assertNull(top.leafage.common.data.core.converter.AbstractTreeNodeConverter.convertValue("missing", "1", Node.class));
        assertThrows(NullPointerException.class,
                () -> top.leafage.common.data.core.converter.AbstractTreeNodeConverter.createNode(null, Set.of()));
    }

    @Test
    void createsPageableWithDefaultSortAndBounds() {
        PagingAndSortService service = new PagingAndSortService() {
        };

        assertEquals("id", Objects.requireNonNull(service.pageable(0, 10, null, false).getSort().getOrderFor("id")).getProperty());
        assertThrows(IllegalArgumentException.class, () -> service.pageable(0, 101, "name", false));
    }

    public static class Node {
        private final Long id;
        private final String name;
        private final Long superiorId;
        private final String code;

        Node(Long id, String name, Long superiorId, String code) {
            this.id = id;
            this.name = name;
            this.superiorId = superiorId;
            this.code = code;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public Long getSuperiorId() {
            return superiorId;
        }

        public String getCode() {
            return code;
        }
    }
}
