package org.flexitech.projects.ecommerce.dto.product_category;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.persistence.repositories.product_category.ProductCategoryRepository;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class ProductCategoryTreeDTO {

	public static Set<Long> expandWithDescendants(Collection<Long> categoryIds,
			ProductCategoryRepository categoryRepository) {

		if (categoryIds == null || categoryIds.isEmpty()) {
			return Collections.emptySet();
		}

		Map<Long, List<Long>> childrenByParent = new HashMap<>();
		for (Object[] row : categoryRepository.findIdAndParentIdOrNull(ActiveStatus.ACTIVE.getCode())) {
			Long id = (Long) row[0];
			Long parentId = (Long) row[1];
			if (parentId != null) {
				childrenByParent.computeIfAbsent(parentId, k -> new ArrayList<>()).add(id);
			}
		}

		Set<Long> result = new HashSet<>();
		Deque<Long> queue = new ArrayDeque<>(categoryIds);

		while (!queue.isEmpty()) {
			Long current = queue.poll();
			if (!result.add(current)) {
				continue;
			}
			List<Long> children = childrenByParent.get(current);
			if (children != null) {
				queue.addAll(children);
			}
		}

		return result;
	}
	
}
