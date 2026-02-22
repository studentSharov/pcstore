package com.pcstore.pcstore.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "build_items",
       indexes = {
           @Index(name="idx_build_items_build", columnList = "build_id"),
           @Index(name="idx_build_items_slot", columnList = "slot_type")
       })
public class BuildItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "build_id", nullable = false)
    private Build build;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot_type", nullable = false, length = 30)
    private BuildSlotType slotType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Для RAM/STORAGE/FANS можна кілька (qty >= 1)
    @Column(nullable = false)
    private int quantity = 1;

    // Для STORAGE підтип: NVME/SATA/HDD (можна тримати і в specs, але так зручніше для UI)
    @Column(name = "sub_type", length = 30)
    private String subType;

    public BuildItem() {}

    public Long getId() { return id; }
    public Build getBuild() { return build; }
    public BuildSlotType getSlotType() { return slotType; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getSubType() { return subType; }

    public void setBuild(Build build) { this.build = build; }
    public void setSlotType(BuildSlotType slotType) { this.slotType = slotType; }
    public void setProduct(Product product) { this.product = product; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }
    public void setSubType(String subType) { this.subType = subType; }
}
