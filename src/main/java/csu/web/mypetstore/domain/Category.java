package csu.web.mypetstore.domain;

import lombok.Data;

import java.io.Serializable;

@Data
public class Category implements Serializable {
    private static final long serialVersionUID = 3992469837058393712L;

    private String categoryId;
    private String name;
    private String description;

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId != null ? categoryId.trim() : null;
    }
}

