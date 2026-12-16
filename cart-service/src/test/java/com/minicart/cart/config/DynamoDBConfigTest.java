package com.minicart.cart.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DynamoDBConfigTest {

    private DynamoDbClient dynamoDbClient;

    @AfterEach
    void tearDown() {
        if (dynamoDbClient != null) {
            dynamoDbClient.close();
        }
    }

    @Test
    void dynamoDbClient_shouldCreateClientWithConfiguredRegion() {
        DynamoDBConfig config = new DynamoDBConfig();

        ReflectionTestUtils.setField(
                config,
                "awsRegion",
                "ap-south-2"
        );

        dynamoDbClient = config.dynamoDbClient();

        assertNotNull(dynamoDbClient);
        assertEquals(
                Region.AP_SOUTH_2,
                dynamoDbClient.serviceClientConfiguration().region()
        );
    }
}
