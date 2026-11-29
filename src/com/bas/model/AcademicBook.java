package com.bas.model;

/**
 * Academic Textbook Entity demonstrating INHERITANCE and POLYMORPHISM.
 * Extends Book and overrides calculateDiscountedPrice() to apply a 15% Student Discount.
 */
public class AcademicBook extends Book {

    private String subjectCourseCode;
    private int semester;

    public AcademicBook(int id, String isbn, String title, String author, String publisher, double price, int stockQuantity, String subjectCourseCode, int semester) {
        super(id, isbn, title, author, publisher, "Academic / Engineering", price, stockQuantity, null);
        this.subjectCourseCode = subjectCourseCode;
        this.semester = semester;
    }

    public String getSubjectCourseCode() {
        return subjectCourseCode;
    }

    public void setSubjectCourseCode(String subjectCourseCode) {
        this.subjectCourseCode = subjectCourseCode;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    /**
     * POLYMORPHISM: 15% Student Academic Discount applied dynamically.
     */
    @Override
    public double calculateDiscountedPrice() {
        return getPrice() * 0.85; // 15% discount for academic books
    }

    @Override
    public String getItemType() {
        return "Academic Textbook (Course: " + subjectCourseCode + ", Sem " + semester + ")";
    }
}
