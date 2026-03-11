package com.Employees.Employees.Configuration;

import com.Employees.Employees.User.DTO.UserCreateDTO;
import com.Employees.Employees.User.Entity.User;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper(){
        ModelMapper modelMapper = new ModelMapper();

        // STRICT matching strategy
        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT);

        // UserCreateDTO to User mapping
        modelMapper.typeMap(UserCreateDTO.class, User.class)
                .addMappings(mapper -> {
                    mapper.skip(User::setId);
                });

        return modelMapper;
    }

}
