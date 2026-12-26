package pl.shopflow.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.shopflow.category.dto.CategoryRequest;
import pl.shopflow.category.dto.CategoryResponse;
import pl.shopflow.common.BusinessException;
import pl.shopflow.common.ErrorCode;
import pl.shopflow.product.ProductRepository;
import pl.shopflow.utils.SlugUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public List<CategoryResponse> getAll() {
        List<CategoryEntity> all = repository.findAll();
        Map<UUID, List<CategoryEntity>> childrenByParentId = groupByParentId(all);

        return all.stream().filter(c -> c.getParent() == null).map(c -> toResponse(c, childrenByParentId)).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String trimmedName = request.name().strip();
        String slug = SlugUtils.toSlug(trimmedName);
        boolean exists = repository.existsBySlug(slug);

        if (exists) {
            throw new BusinessException(ErrorCode.CATEGORY_EXISTS, "Category with this name already exists");
        }

        CategoryEntity parentCategory = getParentCategory(request.parentId());

        CategoryEntity category = new CategoryEntity();

        category.setSlug(slug);
        category.setName(trimmedName);
        category.setParent(parentCategory);

        repository.save(category);

        return new CategoryResponse(category.getId(), category.getName(), category.getSlug(), List.of());
    }

    @Transactional
    public CategoryResponse update(UUID id, CategoryRequest request) {
        CategoryEntity category = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_DOES_NOT_EXIST, "Category not found"));

        String trimmedName = request.name().strip();
        String slug = SlugUtils.toSlug(trimmedName);

        boolean exists = repository.existsBySlugAndIdNot(slug, id);

        if (exists) {
            throw new BusinessException(ErrorCode.CATEGORY_EXISTS, "Category with this name already exists");
        }

        CategoryEntity parentCategory = getParentCategory(request.parentId());

        validateNoCycle(id, parentCategory);

        category.setName(trimmedName);
        category.setSlug(slug);
        category.setParent(parentCategory);

        Map<UUID, List<CategoryEntity>> childrenByParentId = groupByParentId(repository.findAll());

        return toResponse(category, childrenByParentId);
    }

    @Transactional
    public void delete(UUID id) {
        CategoryEntity category = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_DOES_NOT_EXIST, "Category not found"));
        
        if (productRepository.existsByCategoryId(id)) {
            throw new BusinessException(ErrorCode.CATEGORY_HAS_PRODUCTS, "Category has products and cannot be deleted");
        }

        if (repository.existsByParentId(id)) {
            throw new BusinessException(ErrorCode.CATEGORY_HAS_CHILDREN, "Category has subcategories and cannot be deleted");
        }

        repository.delete(category);
    }

    private Map<UUID, List<CategoryEntity>> groupByParentId(List<CategoryEntity> categories) {
        return categories.stream()
                .filter(c -> c.getParent() != null)
                .collect(Collectors.groupingBy(c -> c.getParent().getId()));
    }

    private CategoryResponse toResponse(CategoryEntity category, Map<UUID, List<CategoryEntity>> childrenByParentId) {
        List<CategoryEntity> children = childrenByParentId.getOrDefault(category.getId(), List.of());
        List<CategoryResponse> childResponses = children.stream().map(c -> toResponse(c, childrenByParentId)).toList();

        return new CategoryResponse(category.getId(), category.getName(), category.getSlug(), childResponses);
    }

    private void validateNoCycle(UUID id, CategoryEntity newParent) {
        CategoryEntity current = newParent;

        while (current != null) {
            if (current.getId().equals(id)) {
                throw new BusinessException(ErrorCode.CATEGORY_CYCLE, "Category cannot be moved under itself or one of its subcategories");
            }

            current = current.getParent();
        }
    }

    private CategoryEntity getParentCategory(UUID parentId) {
        if (parentId == null) {
            return null;
        }

        return repository.findById(parentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_DOES_NOT_EXIST, "Parent category not found"));
    }
}
