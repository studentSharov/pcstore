package com.pcstore.pcstore.repository;

import com.pcstore.pcstore.entity.BuildItem;
import com.pcstore.pcstore.entity.BuildSlotType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildItemRepository extends JpaRepository<BuildItem, Long> {
    List<BuildItem> findByBuild_IdAndSlotType(Long buildId, BuildSlotType slotType);
}
