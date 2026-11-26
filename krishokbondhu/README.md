# কৃষকবন্ধু (Spring Boot, Java 21)

## আগে MySQL ঠিক করুন
1. MySQL Workbench-এ `krishokbondhu` database বানান (utf8mb4)।
2. `src/main/resources/application.properties` খুলে `YOUR_MYSQL_PASSWORD`-এর জায়গায় আপনার root password বসান।
3. প্রথমবার চালালে টেবিল নিজে তৈরি হবে এবং ডেমো data বসবে।

## চালানোর নিয়ম
1. VS Code-এ এই ফোল্ডার খুলুন (Extension Pack for Java দরকার)।
2. `KrishokbondhuApplication.java` খুলে Run চাপুন, অথবা terminal-এ: `mvn spring-boot:run`
3. ব্রাউজারে যান: http://localhost:8080

## OOP কোথায়
- Abstraction: `User`, `Crop`
- Inheritance: `Farmer/Buyer extends User`, `Rice/Wheat/Vegetable extends Crop`
- Polymorphism: `Crop.expectedYield()` প্রতিটি ফসলে আলাদা ফল দেয়
- Interface: `Sellable` (`Listing implements Sellable`)
- Encapsulation: সব field `private`
- Database: Spring Data JPA (`Crop`: Rice/Wheat/Vegetable একই টেবিলে `crop_type` দিয়ে, `User`: Farmer/Buyer একই টেবিলে `user_type` দিয়ে)
- Composition: `Farmer` এর ভেতরে `List<Crop>`
