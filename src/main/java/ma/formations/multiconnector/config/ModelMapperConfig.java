package ma.formations.multiconnector.config;

import lombok.AllArgsConstructor;
import ma.formations.multiconnector.common.CommonTools;
import org.modelmapper.AbstractConverter;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.text.ParseException;
import java.util.Date;

@Configuration
@AllArgsConstructor
public class ModelMapperConfig {
    private CommonTools tools;

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.LOOSE);

        Converter<Date, String> dateToStringConverter = new AbstractConverter<>() {
            @Override
            public String convert(Date date) {
                return tools.dateToString(date);
            }
        };

        Converter<String, Date> stringToDateConverter = new AbstractConverter<>() {
            @Override
            public Date convert(String s) {
                try {
                    return tools.stringToDate(s);
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        modelMapper.addConverter(dateToStringConverter);
        modelMapper.addConverter(stringToDateConverter);
        modelMapper.getConfiguration().setPreferNestedProperties(false);
        modelMapper.typeMap(ma.formations.multiconnector.service.model.BankAccount.class,
                ma.formations.multiconnector.dtos.bankaccount.BankAccountDto.class)
                .addMappings(m -> m.using(ctx -> {
                    ma.formations.multiconnector.service.model.Customer c = (ma.formations.multiconnector.service.model.Customer) ctx.getSource();
                    return c == null ? null : ma.formations.multiconnector.dtos.customer.CustomerDto.builder()
                            .id(c.getId()).username(c.getUsername()).identityRef(c.getIdentityRef())
                            .firstname(c.getFirstname()).lastname(c.getLastname()).build();
                }).map(ma.formations.multiconnector.service.model.BankAccount::getCustomer,
                        ma.formations.multiconnector.dtos.bankaccount.BankAccountDto::setCustomer));
        return modelMapper;
    }
}


