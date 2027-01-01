package com.example.finance.category;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    public List<CategoryResponse> list(Long userId) {
        return categories.findAllByUserIdOrderByKindAscNameAsc(userId).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse get(Long userId, Long id) {
        return CategoryResponse.from(find(userId, id));
    }

    public CategoryResponse create(Long userId, CategoryRequest request) {
        return save(new Category(userId, request.name().strip(), request.kind()));
    }

    public CategoryResponse rename(Long userId, Long id, RenameCategoryRequest request) {
        Category category = find(userId, id);
        category.rename(request.name().strip());
        return save(category);
    }

    public void delete(Long userId, Long id) {
        Category found = find(userId, id);
        try {
            categories.delete(found);
        } catch (DataIntegrityViolationException e) {
            throw CategoryException.inUse();
        }
    }

    private Category find(Long userId, Long id) {
        return categories.findByIdAndUserId(id, userId).orElseThrow(CategoryException::notFound);
    }

    private CategoryResponse save(Category category) {
        try {
            return CategoryResponse.from(categories.saveAndFlush(category));
        } catch (DataIntegrityViolationException e) {
            throw CategoryException.duplicate();
        }
    }
}
