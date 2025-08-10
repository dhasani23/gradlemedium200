package com.gradlemedium200.ordermanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gradlemedium200.ordermanagement.mapper.OrderMapper;
import com.gradlemedium200.ordermanagement.mapper.OrderItemMapper;
import com.gradlemedium200.ordermanagement.mapper.ShoppingCartMapper;
import com.gradlemedium200.ordermanagement.mapper.CartItemMapper;
import com.gradlemedium200.ordermanagement.mapper.ShippingInfoMapper;
import com.gradlemedium200.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Configuration class for Order Management module.
 * 
 * This class defines all the beans required for the Order Management module,
 * particularly the mapper beans that handle conversion between entities and DTOs.
 */
@Configuration
public class OrderManagementConfig {

    @Autowired
    private UserService userService;

    /**
     * Creates and configures the OrderMapper bean.
     * This mapper is responsible for converting between Order entities and DTOs.
     * 
     * @return the configured OrderMapper instance
     */
    @Bean
    public OrderMapper orderMapper() {
        return new OrderMapper(orderItemMapper(), shippingInfoMapper());
    }
    
    /**
     * Creates and configures the OrderItemMapper bean.
     * This mapper is responsible for converting between OrderItem entities and DTOs.
     * 
     * @return the configured OrderItemMapper instance
     */
    @Bean
    public OrderItemMapper orderItemMapper() {
        return new OrderItemMapper();
    }
    
    /**
     * Creates and configures the ShoppingCartMapper bean.
     * This mapper is responsible for converting between ShoppingCart entities and DTOs.
     * 
     * @return the configured ShoppingCartMapper instance
     */
    @Bean
    public ShoppingCartMapper shoppingCartMapper() {
        return new ShoppingCartMapper(cartItemMapper(), userService);
    }
    
    /**
     * Creates and configures the CartItemMapper bean.
     * This mapper is responsible for converting between CartItem entities and DTOs.
     * 
     * @return the configured CartItemMapper instance
     */
    @Bean
    public CartItemMapper cartItemMapper() {
        return new CartItemMapper();
    }
    
    /**
     * Creates and configures the ShippingInfoMapper bean.
     * This mapper is responsible for converting between ShippingInfo entities and DTOs.
     * 
     * @return the configured ShippingInfoMapper instance
     */
    @Bean
    public ShippingInfoMapper shippingInfoMapper() {
        return new ShippingInfoMapper();
    }
    
    // TODO: Consider adding validation for mapper configurations
    
    // FIXME: Ensure circular dependencies between mappers are handled properly
}