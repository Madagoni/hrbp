package com.example.Hr.Hrbp.Config;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ApplicationConfigRepo extends JpaRepository<ApplicationConfiguration, Integer>{

}
