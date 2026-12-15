package com.example.projectviettravel.utils;

import com.example.projectviettravel.R;

public class CategoryIconMapper {
    public static int mappingIconByCategoryId(String categoryId) {
        switch (categoryId) {
            case "nature":
                return R.drawable.ic_category_nature;
            case "architecture":
                return R.drawable.ic_category_architecture;
            case "history":
                return R.drawable.ic_category_history;
            case "spiritual":
                return R.drawable.ic_category_spiritual;
            case "entertainment":
                return R.drawable.ic_category_entertainment;
            case "culture":
                return R.drawable.ic_category_culture;
            case "beach":
                return R.drawable.ic_category_beach;
            case "ecotourism":
                return R.drawable.ic_category_ecotourism;
            default:
                return 0;
        }
    }
}
