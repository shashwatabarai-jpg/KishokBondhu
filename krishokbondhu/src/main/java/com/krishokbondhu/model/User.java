package com.krishokbondhu.model;

import jakarta.persistence.*;

/** ABSTRACTION: User is an incomplete idea; only Farmer / Buyer are real. */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ENCAPSULATION: fields are private, access only through methods
    private String name;
    private String phone;

    protected User() { }   // JPA-র জন্য দরকার

    protected User(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Long getId()      { return id; }
    public String getName()  { return name; }
    public String getPhone() { return phone; }

    /** Every subclass must define its own role (POLYMORPHISM). */
    public abstract String getRole();
}
