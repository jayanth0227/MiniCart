
package com.minicart.cart.test;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;

@Component
public class DynamoDBConnectionTest implements CommandLineRunner {

    private final DynamoDbClient dynamoDbClient;

    public DynamoDBConnectionTest(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }

    @Override
    public void run(String... args) {

        DescribeTableRequest request = DescribeTableRequest.builder()
                .tableName("minicart_cart")
                .build();

        DescribeTableResponse response =
                dynamoDbClient.describeTable(request);

        System.out.println("================================");
        System.out.println("DynamoDB Connection Successful!");
        System.out.println("Table Name: " +
                response.table().tableName());
        System.out.println("Table Status: " +
                response.table().tableStatus());
        System.out.println("================================");
    }
}
