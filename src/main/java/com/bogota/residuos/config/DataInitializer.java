package com.bogota.residuos.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bogota.residuos.model.AppUser;
import com.bogota.residuos.model.DisposalPoint;
import com.bogota.residuos.model.Role;
import com.bogota.residuos.repo.AppUserRepository;
import com.bogota.residuos.repo.DisposalPointRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(AppUserRepository userRepository,
                               DisposalPointRepository pointRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setDisplayName("Administrador");
                admin.setRole(Role.ADMIN);
                admin.setPassword(passwordEncoder.encode("admin123"));

                AppUser user = new AppUser();
                user.setUsername("usuario");
                user.setDisplayName("Usuario");
                user.setRole(Role.USER);
                user.setPassword(passwordEncoder.encode("user123"));

                userRepository.save(admin);
                userRepository.save(user);
            }

            if (pointRepository.count() == 0) {
                DisposalPoint p1 = new DisposalPoint();
                p1.setName("Punto Verde Calle 80");
                p1.setAddress("Calle 80 con Av. Boyaca");
                p1.setDescription("Recepcion de residuos reciclables y voluminosos en jornada diurna.");
                p1.setRouteInfo("Ruta norte: Calle 80 -> Av. Boyaca -> acceso principal.");
                p1.setScheduleInfo("Lun-Sab 7:00-18:00");
                p1.setLatitude(4.7081);
                p1.setLongitude(-74.0891);

                DisposalPoint p2 = new DisposalPoint();
                p2.setName("Punto Verde Tunal");
                p2.setAddress("Cra 24 con Calle 48 Sur");
                p2.setDescription("Punto de entrega para residuos de hogar y escombros pequenos.");
                p2.setRouteInfo("Ruta sur: Autopista Sur -> Av. Boyaca -> acceso parque.");
                p2.setScheduleInfo("Mar-Dom 8:00-17:00");
                p2.setLatitude(4.5725);
                p2.setLongitude(-74.1466);

                DisposalPoint p3 = new DisposalPoint();
                p3.setName("Punto Verde Usaquen");
                p3.setAddress("Cra 7 con Calle 116");
                p3.setDescription("Recepcion de reciclaje y electronicos en horario extendido.");
                p3.setRouteInfo("Ruta oriente: Autopista Norte -> Calle 116 -> Cra 7.");
                p3.setScheduleInfo("Lun-Vie 7:00-19:00");
                p3.setLatitude(4.7032);
                p3.setLongitude(-74.0306);

                pointRepository.save(p1);
                pointRepository.save(p2);
                pointRepository.save(p3);
            }
        };
    }
}
