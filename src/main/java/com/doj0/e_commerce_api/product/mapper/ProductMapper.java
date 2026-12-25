package com.doj0.e_commerce_api.product.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.category.entity.Category;
import com.doj0.e_commerce_api.category.mapper.CategoryMapper;
import com.doj0.e_commerce_api.product.dto.request.CreateProductRequest;
import com.doj0.e_commerce_api.product.dto.request.UpdateProductRequest;
import com.doj0.e_commerce_api.product.dto.response.ProductInventory;
import com.doj0.e_commerce_api.product.dto.response.ProductReference;
import com.doj0.e_commerce_api.product.dto.response.ProductResponse;
import com.doj0.e_commerce_api.product.entity.Product;

@Component
public class ProductMapper {

    private final CategoryMapper categoryMapper;

    public ProductMapper(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public Product toEntity(
        CreateProductRequest dto,
        Category category
    ) {
        Product product = new Product();

        product.setSku(dto.getSku() != null ? dto.getSku().trim() : null);
        product.setName(dto.getName() != null ? dto.getName().trim() : null);
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(category);

        if (dto.getActive() != null) {
            product.setActive(dto.getActive());
        }

        return product;
    }

    public void updateEntity(
        UpdateProductRequest dto,
        Product product,
        Category category
    ) {
        product.setSku(dto.getSku() != null ? dto.getSku().trim() : null);
        product.setName(dto.getName() != null ? dto.getName().trim() : null);
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(category);
        product.setActive(dto.getActive());
    }

    public ProductResponse toResponse(
        Product product
    ) {
        if (product == null) return null;

        ProductResponse res = new ProductResponse();

        res.setId(product.getId());
        res.setSku(product.getSku());
        res.setName(product.getName());
        res.setDescription(product.getDescription());
        res.setPrice(product.getPrice());
        res.setCategory(categoryMapper.toReference(product.getCategory()));
        res.setActive(product.isActive());
        res.setInventory(toProductInventory(product));
        res.setCreatedAt(product.getCreatedAt());
        res.setUpdatedAt(product.getUpdatedAt());

        return res;
    }

    public ProductReference toReference(
        Product product
    ) {
        if (product == null) return null;

        ProductReference ref = new ProductReference();

        ref.setId(product.getId());
        ref.setSku(product.getSku());
        ref.setName(product.getName());
        ref.setPrice(product.getPrice());
        ref.setInventory(toProductInventory(product));

        return ref;
    }

    // Helper

    private ProductInventory toProductInventory(
        Product product
    ) {
        if (product == null) return null;

        ProductInventory prdInv = new ProductInventory();

        prdInv.setQuantityOnHand(product.getInventory().getQuantityOnHand());
        prdInv.setReservedQuantity(product.getInventory().getReservedQuantity());

        return prdInv;
    }
}
