package example.devops.services;

import example.platform.PipelineDto;
import example.devops.entity.Pipeline;
import example.devops.entity.PipelineStatus;
import example.devops.repository.PipelineRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PipelineService {

    private final PipelineRepository pipelineRepository;

    @Autowired
    public PipelineService(PipelineRepository pipelineRepository) {
        this.pipelineRepository = pipelineRepository;
    }

    public Page<PipelineDto> getAllPipelines(Pageable pageable) {
        return pipelineRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    public Optional<PipelineDto> getPipelineById(UUID id) {
        return pipelineRepository.findById(id)
                .map(this::mapToDto);
    }

    public List<PipelineDto> getActivePipelinesByCluster(UUID clusterId) {
        return pipelineRepository.findByClusterIdAndStatus(clusterId, PipelineStatus.ACTIVE)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private PipelineDto mapToDto(Pipeline pipeline) {
        PipelineDto dto = new PipelineDto();
        dto.setId(pipeline.getId());
        dto.setName(pipeline.getName());
        dto.setStatus(pipeline.getStatus());
        dto.setClusterName(pipeline.getCluster().getName());
        dto.setCreatedAt(pipeline.getCreatedAt());
        dto.setUpdatedAt(pipeline.getUpdatedAt());
        return dto;
    }
}
