package main;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class DevopsApplication implements CommandLineRunner {

	@Autowired
	private KubernetesClient kubernetesClient;

	public static void main(String[] args) {
		SpringApplication.run(DevopsApplication.class, args);
	}

	@Override
	public void run(String... args) {
		System.out.println("The cluster version is:" + kubernetesClient.getKubernetesVersion());
	}

}
