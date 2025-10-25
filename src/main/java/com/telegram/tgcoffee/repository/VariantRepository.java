package com.telegram.tgcoffee.repository;

import com.telegram.tgcoffee.entity.CartItem;
import com.telegram.tgcoffee.entity.MenuItem;
import com.telegram.tgcoffee.entity.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VariantRepository extends JpaRepository<Variant, Long> {
    List<Variant> findAllByMenuItemOrderByIdAsc(MenuItem item);
}

