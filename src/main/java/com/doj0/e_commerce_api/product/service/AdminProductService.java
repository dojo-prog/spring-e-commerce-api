package com.doj0.e_commerce_api.product.service;

import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.category.entity.Category;
import com.doj0.e_commerce_api.category.repository.CategoryRepository;
import com.doj0.e_commerce_api.common.exception.custom.category.CategoryNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.product.ProductAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.product.ProductNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.product.SkuAlreadyExistsException;
import com.doj0.e_commerce_api.inventory.entity.Inventory;
import com.doj0.e_commerce_api.inventory.repository.InventoryRepository;
import com.doj0.e_commerce_api.product.dto.request.CreateProductRequest;
import com.doj0.e_commerce_api.product.dto.request.ProductSearchRequest;
import com.doj0.e_commerce_api.product.dto.request.UpdateProductRequest;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.mapper.ProductMapper;
import com.doj0.e_commerce_api.product.repository.ProductRepository;
import com.doj0.e_commerce_api.product.specification.ProductSpecification;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    private final ProductMapper productMapper;

    public Page<Product> getProducts(
        ProductSearchRequest req
    ) {
        Specification<Product> spec =
            (root, query, cb) -> cb.conjunction();

        if (req.getKeyword() != null) {
            spec = spec.and(
                ProductSpecification.hasKeyword(req.getKeyword())
            );
        }

        if (req.getCategoryId() != null) {
            spec = spec.and(
                ProductSpecification.hasCategory(req.getCategoryId())
            );
        }

        if (req.getActive() != null) {
            spec = spec.and(
                ProductSpecification.active(req.getActive())
            );
        }

        if (req.getMinPrice() != null) {
            spec = spec.and(
                ProductSpecification.minPrice(req.getMinPrice())
            );
        }

        if (req.getMaxPrice() != null) {
            spec = spec.and(
                ProductSpecification.maxPrice(req.getMaxPrice())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(),
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortBy().getField()
            )
        );

        return productRepository.findAll(spec, pageable);
    }

    public Product getProductById(UUID id) {
        return productRepository.findById(id)
            .orElseThrow(() ->
                new ProductNotFoundException("Product not found")
            );
    }

    @Transactional
    public Product createProduct(
        CreateProductRequest req
    ) {
        String sku = req.getSku().trim();
        String name = req.getName().trim();

        if (productRepository.existsBySku(sku)) {
            throw new SkuAlreadyExistsException("SKU already exists");
        }

        Category category = resolveCategory(req.getCategoryId());

        if (category != null &&
            productRepository.existsByNameAndCategoryId(
                name,
                category.getId()
            )
        ) {
            throw new ProductAlreadyExistsException(
                "Product already exists in this category"
            );
        }

        Product product = productMapper.toEntity(req, category);

        Product savedProduct = productRepository.save(product);
        
        Inventory inventory = new Inventory();

        inventory.setProduct(savedProduct);
        inventory.setQuantityOnHand(0);
        inventory.setReservedQuantity(0);

        inventoryRepository.save(inventory);

        return savedProduct;
    }

    @Transactional
    public Product updateProduct(
        UUID id,
        UpdateProductRequest req
    ) {
        Product product = productRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new ProductNotFoundException("Product not found")
            );

        String sku = req.getSku().trim();
        String name = req.getName().trim();
        UUID categoryId = req.getCategoryId();

        if (!product.getSku().equals(sku) &&
            productRepository.existsBySku(sku)
        ) {
            throw new SkuAlreadyExistsException("SKU already exists");
        }

        UUID currentCategoryId = product.getCategory() != null
            ? product.getCategory().getId()
            : null;

        boolean nameChanged = !product.getName().equals(name);
        boolean categoryChanged = !Objects.equals(
            currentCategoryId,
            categoryId
        );

        if (categoryId != null &&
            (nameChanged || categoryChanged) &&
            productRepository.existsByNameAndCategoryId(
                name,
                categoryId
            )
        ) {
            throw new ProductAlreadyExistsException(
                "Product already exists in this category"
            );
        }

        Category category = resolveCategory(categoryId);

        productMapper.updateEntity(req, product, category);

        return product;
    }

    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new ProductNotFoundException("Product not found")
            );

        productRepository.delete(product);
    }

    // Helper

    private Category resolveCategory(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findById(categoryId)
            .orElseThrow(() ->
                new CategoryNotFoundException("Category not found")
            );
    }
}
