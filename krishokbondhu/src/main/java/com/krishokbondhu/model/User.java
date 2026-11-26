package com.krishokbondhu.model;

import jakarta.persistence.*;

/** ABSTRACTION: User is an incomplete idea; only Farmer / Buyer are real. */
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "phone"))
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ENCAPSULATION: fields are private, access only through methods
    private String name;
    private String phone;
    private String passwordHash;   // BCrypt হ্যাশ; আসল পাসওয়ার্ড রাখা হয় না

    protected User() { }   // JPA-র জন্য দরকার

    protected User(String name, String phone, String passwordHash) {
        this.name = name;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }

    public Long getId()             { return id; }
    public String getName()         { return name; }
    public String getPhone()        { return phone; }
    public String getPasswordHash() { return passwordHash; }

    /** Every subclass defines its own role code: "farmer" or "buyer" (POLYMORPHISM). */
    public abstract String getRole();

    public boolean isFarmer() { return "farmer".equals(getRole()); }
}
