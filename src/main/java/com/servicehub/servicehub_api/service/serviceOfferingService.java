package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.ServiceOfferingRequest;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.model.ServiceOffering;
import com.servicehub.servicehub_api.model.usuario;
import com.servicehub.servicehub_api.repository.serviceOfferingRepository;
import com.servicehub.servicehub_api.Util.Sanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class serviceOfferingService {

    @Autowired
    private serviceOfferingRepository serviceOfferingRepository;

    @Autowired
    private usuarioService usuarioService;

    // Catálogo público: só serviços ativos
    public Page<ServiceOffering> listarAtivos(Pageable pageable) {
        return serviceOfferingRepository.findByActiveTrue(pageable);
    }

    public ServiceOffering buscarPorId(Long id) {
        return serviceOfferingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado"));
    }

    // O prestador vem do token (emailLogado), nunca do corpo: evita mass assignment
    public ServiceOffering criar(ServiceOfferingRequest dados, String emailLogado) {
        usuario prestador = usuarioService.buscarPorEmail(emailLogado);
        if (prestador.getRole() != Role.PROVIDER) {
            throw new AccessDeniedException("Só prestadores publicam serviços");
        }
        ServiceOffering novo = new ServiceOffering();
        novo.setTitle(Sanitizer.limpar(dados.getTitle()));
        novo.setDescription(Sanitizer.limpar(dados.getDescription()));
        novo.setPrice(dados.getPrice());
        novo.setCategory(dados.getCategory());
        novo.setProvider(prestador);
        return serviceOfferingRepository.save(novo);
    }

    // Exclusão lógica: a ordem antiga continua apontando para o serviço
    public void desativar(Long id, String emailLogado) {
        ServiceOffering servico = buscarPorId(id);
        usuario logado = usuarioService.buscarPorEmail(emailLogado);
        boolean ehDono = servico.getProvider().getId().equals(logado.getId());
        if (logado.getRole() != Role.ADMIN && !ehDono) {
            throw new AccessDeniedException("Acesso negado");
        }
        servico.setActive(false);
        serviceOfferingRepository.save(servico);
    }
}
