package org.flexitech.projects.ecommerce.services.product_category;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.product_category.ProductCategoryRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository productCategoryRepository;
    private final AuthenticationService authenticationService;
    private final ImageUtils imageUtils;

    public ProductCategoryServiceImpl(ProductCategoryRepository productCategoryRepository, ImageUtils imageUtils, AuthenticationService authenticationService) {
        this.productCategoryRepository = productCategoryRepository;
		this.authenticationService = authenticationService;
		this.imageUtils = imageUtils;
    }

    /**
     * Create or update a category (managed by developer)
     */
    @Override
    public ProductCategoryDTO manageProductCategory(ProductCategoryDTO dto) throws Exception {
        ProductCategory category;

        User loggedUser = authenticationService.getLoggedInUser();
        Date current = new Date();
        if (dto.getId() != null) {
            category = productCategoryRepository.findById(dto.getId())
                    .orElseThrow(() -> new Exception("Category not found with id: " + dto.getId()));
            category.setUpdatedBy(loggedUser);
            category.setUpdatedTime(current);
        } else {
            category = new ProductCategory();
            category.setCreatedBy(loggedUser);
            category.setCreatedTime(current);
        }

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setIconImage(dto.getIconImage());
        category.setStatus(dto.getStatus());
        category.setSequence(dto.getSequence());

        if (dto.getParentId() != null) {
            ProductCategory parent = productCategoryRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new Exception("Parent category not found with id: " + dto.getParentId()));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        ProductCategory saved = productCategoryRepository.save(category);
        
        if (CommonValidators.isValidObject(dto.getIconImageFile()) && !dto.getIconImageFile().isEmpty() && dto.getIconImageFile().getSize() > 0) {
            if (saved.getIconImage() != null) {
                imageUtils.deleteImage(saved.getIconImage());
            }
            
            String imagePath = imageUtils.uploadImage(
                dto.getIconImageFile(), 
                "product-category", 
                saved.getId()
            );
            saved.setIconImage(imagePath);
            saved = this.productCategoryRepository.save(saved);
        }
        
        return new ProductCategoryDTO(saved);
    }

    /**
     * Get all top-level (parent) categories
     */
    @Override
    public List<ProductCategoryDTO> getAllParentCategories(Integer status) throws Exception {
        List<ProductCategory> parents;

        if (status != null) {
            parents = productCategoryRepository.findByParentIsNullAndStatus(status);
        } else {
            parents = productCategoryRepository.findByParentIsNull();
        }

        return parents.stream()
                .map(pc -> buildRecursiveCategoryDTO(pc))
                .collect(Collectors.toList());
    }

    /**
     * Get category by ID
     */
    @Override
    public ProductCategoryDTO getProductCategoryById(Long id) throws Exception {
        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() -> new Exception("Category not found with id: " + id));
        return buildRecursiveCategoryDTO(category);
    }

    /**
     * Get all subcategories for a given parent
     */
    @Override
    public List<ProductCategoryDTO> getSubCategoriesByParentId(Long parentId) throws Exception {
        List<ProductCategory> subs = productCategoryRepository.findSubCategories(parentId);
        return subs.stream()
                .map(pc -> buildRecursiveCategoryDTO(pc))
                .collect(Collectors.toList());
    }

    /**
     * Soft or hard delete category
     */
    @Override
    public boolean deteleteProductCategory(Long id) throws Exception {
        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() -> new Exception("Category not found with id: " + id));

        // Example: hard delete
        productCategoryRepository.delete(category);

        log.info("Deleted category with id: {}", id);
        return true;
    }

    /**
     * Recursive DTO builder
     */
    private ProductCategoryDTO buildRecursiveCategoryDTO(ProductCategory category) {
        ProductCategoryDTO dto = new ProductCategoryDTO(category);

        List<ProductCategory> children = productCategoryRepository.findByParent(category);
        if (children != null && !children.isEmpty()) {
            dto.setSubCategories(children.stream()
                    .map(this::buildRecursiveCategoryDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }
    
    @Override
    public List<ProductCategoryDTO> getCategoryTree() {
        List<ProductCategory> rootCategories = productCategoryRepository.findByParentIsNullOrderBySequenceAsc();
        return rootCategories.stream()
                .map(this::convertToDTOWithChildren)
                .collect(Collectors.toList());
    }

    private ProductCategoryDTO convertToDTOWithChildren(ProductCategory category) {
        ProductCategoryDTO dto = new ProductCategoryDTO(category);
        
        // Get children recursively
        List<ProductCategory> children = productCategoryRepository.findByParentOrderBySequenceAsc(category);
        List<ProductCategoryDTO> childDTOs = children.stream()
                .map(this::convertToDTOWithChildren)
                .collect(Collectors.toList());
        
        dto.setSubCategories(childDTOs);
        return dto;
    }

    @Override
    public void updateCategoryStatus(Long id, Integer status) {
        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        category.setStatus(status);
        productCategoryRepository.save(category);
    }
}

