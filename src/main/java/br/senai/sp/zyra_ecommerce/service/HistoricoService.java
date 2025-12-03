package br.senai.sp.zyra_ecommerce.service;

import br.senai.sp.zyra_ecommerce.model.Historico;
import br.senai.sp.zyra_ecommerce.model.User;
import br.senai.sp.zyra_ecommerce.repository.HistoricoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HistoricoService {

    @Autowired
    private HistoricoRepository historicoRepository;

    public HistoricoService(HistoricoRepository historicoRepository) {
        this.historicoRepository = historicoRepository;
    }

    @Transactional
    public Historico getOrCreateHistorico(User user){
        return historicoRepository.findByUser(user).orElseGet(() ->{
            Historico novoHistorico = new Historico();
            novoHistorico.setUser(user);
            return historicoRepository.save(novoHistorico);
        });
    }

    public Historico getHistoricoDoUsuario(User user){
        return historicoRepository.findByUser(user).orElse(null);
    }

}
