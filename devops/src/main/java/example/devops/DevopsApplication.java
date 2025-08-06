package example.devops;


import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class DevopsApplication {
	@Autowired
	private KubernetesClient kubernetesClient;

	public static void main(String[] args) {
		SpringApplication.run(DevopsApplication.class, args);
	}

	

}
