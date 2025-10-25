package com.telegram.tgcoffee.repository;

import com.telegram.tgcoffee.entity.Category;
import com.telegram.tgcoffee.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByIsActiveTrueOrderByCategoryIdAsc();
}
