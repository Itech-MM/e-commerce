package org.flexitech.projects.ecommerce.dto.item;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.dto.excel.CommonImportDTO;

import com.alibaba.excel.annotation.ExcelProperty;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ItemImportDTO extends CommonImportDTO{

    @ExcelProperty(value = "Product Name", index = 0)
    @NotBlank(message = "{NotBlank.ItemImportDTO.productName}")
    private String productName;

    @ExcelProperty(value = "Product Name (Myanmar)", index = 1)
    @NotBlank(message = "{NotBlank.ItemImportDTO.productNameMm}")
    private String productNameMm;

    @ExcelProperty(value = "Product Code", index = 2)
    @NotBlank(message = "{NotBlank.ItemImportDTO.productCode}")
    private String productCode;

    @ExcelProperty(value = "Product Image", index = 3)
    private String productImage;

    @ExcelProperty(value = "Price", index = 4)
    private BigDecimal price;

    @ExcelProperty(value = "Brand Name", index = 5)
    private String brandName;

    @ExcelProperty(value = "Brand Name (Myanmar)", index = 6)
    private String brandNameMm;

    @ExcelProperty(value = "Brand Logo", index = 7)
    private String brandLogo;

    @ExcelProperty(value = "Product Type Name", index = 8)
    private String productTypeName;

    @ExcelProperty(value = "Product Type Name (Myanmar)", index = 9)
    private String productTypeNameMm;

    @ExcelProperty(value = "Product Type Icon Image", index = 10)
    private String productTypeIconImage;

    @ExcelProperty(value = "Product Category Name", index = 11)
    private String productCategoryName;

    @ExcelProperty(value = "Product Category Description", index = 12)
    private String productCategoryDescription;

    @ExcelProperty(value = "Product Category Image", index = 13)
    private String productCategoryImage;

    @ExcelProperty(value = "Item Name", index = 14)
    private String itemName;

    @ExcelProperty(value = "Item Name (Myanmar)", index = 15)
    private String itemNameMm;

    @ExcelProperty(value = "Item Code", index = 16)
    private String itemCode;

    @ExcelProperty(value = "Item Quantity", index = 17)
    private Integer itemQuantity;

    @ExcelProperty(value = "Item Original Price", index = 18)
    private BigDecimal itemOriginalPrice;

    @ExcelProperty(value = "Item Sell Price", index = 19)
    private BigDecimal itemSellPrice;

    @ExcelProperty(value = "Item Sequence", index = 20)
    private Integer itemSequence;

    @ExcelProperty(value = "New Arrival Status", index = 21)
    private Integer itemNewArrivalStatus;

    @ExcelProperty(value = "Popular Status", index = 22)
    private Integer itemPopularStatus;

    @ExcelProperty(value = "Promotion Status", index = 23)
    private Integer itemPromotionStatus;

    @ExcelProperty(value = "Item Color Code", index = 24)
    private String itemColorCode;

    @ExcelProperty(value = "Item Size Name", index = 25)
    private String itemSizeName;

    @ExcelProperty(value = "Item Default Image", index = 26)
    private String itemDefaultImage;

    @ExcelProperty(value = "Item Image 1", index = 27)
    private String itemImage1;

    @ExcelProperty(value = "Item Image 2", index = 28)
    private String itemImage2;

    @ExcelProperty(value = "Item Image 3", index = 29)
    private String itemImage3;

    @ExcelProperty(value = "Item Image 4", index = 30)
    private String itemImage4;
}
