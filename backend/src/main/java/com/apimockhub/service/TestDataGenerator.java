package com.apimockhub.service;

import net.datafaker.Faker;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates realistic but generic test data records using DataFaker.
 * Fields are intentionally generic so they work for any API type.
 * Schema-aware generation will be introduced in a future AI-assisted version.
 */
@Component
public class TestDataGenerator {

    private final Faker faker;

    public TestDataGenerator() {
        this.faker = new Faker();
    }

    /**
     * Generate a flat record for Excel/CSV output.
     * Fields are generic and API-agnostic.
     *
     * @param lookupField the project's lookup field name (e.g., "customerId")
     * @param index sequential index for predictable IDs
     * @return ordered map of field names to values
     */
    public Map<String, String> generateFlatRecord(String lookupField, int index) {
        Map<String, String> record = new LinkedHashMap<>();

        record.put(lookupField, String.valueOf(1000 + index));
        record.put("name", faker.name().fullName());
        record.put("description", faker.lorem().sentence());
        record.put("status", faker.options().option("Active", "Inactive", "Pending", "Approved"));
        record.put("email", faker.internet().emailAddress());
        record.put("phone", faker.phoneNumber().cellPhone());
        record.put("city", faker.address().city());
        record.put("country", faker.address().country());
        record.put("createdDate", faker.date().birthday().toString());

        return record;
    }

    /**
     * Generate a richer record with nested objects for JSON Repository output.
     *
     * @param lookupField the project's lookup field name
     * @param index sequential index for predictable IDs
     * @return ordered map with nested address object
     */
    public Map<String, Object> generateRichRecord(String lookupField, int index) {
        Map<String, Object> record = new LinkedHashMap<>();

        record.put(lookupField, String.valueOf(1000 + index));
        record.put("name", faker.name().fullName());
        record.put("description", faker.lorem().sentence());
        record.put("status", faker.options().option("Active", "Inactive", "Pending", "Approved"));
        record.put("email", faker.internet().emailAddress());
        record.put("phone", faker.phoneNumber().cellPhone());

        Map<String, String> address = new LinkedHashMap<>();
        address.put("street", faker.address().streetAddress());
        address.put("city", faker.address().city());
        address.put("state", faker.address().state());
        address.put("country", faker.address().country());
        address.put("zipCode", faker.address().zipCode());
        record.put("address", address);

        Map<String, String> metadata = new LinkedHashMap<>();
        metadata.put("createdDate", faker.date().birthday().toString());
        metadata.put("source", "generated");
        record.put("metadata", metadata);

        return record;
    }

    /**
     * Get flat headers for Excel/CSV generation.
     */
    public String[] getFlatHeaders(String lookupField) {
        return new String[]{
                lookupField, "name", "description", "status", "email",
                "phone", "city", "country", "createdDate"
        };
    }
}
