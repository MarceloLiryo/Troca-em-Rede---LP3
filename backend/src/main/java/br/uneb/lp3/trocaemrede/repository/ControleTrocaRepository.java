package br.uneb.lp3.trocaemrede.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ControleTrocaRepository {

    private final JdbcTemplate banco;

    public ControleTrocaRepository(JdbcTemplate banco) {
        this.banco = banco;
    }

    // A trava pertence à transação e o H2 a libera no commit ou no rollback.
    public void bloquear() {
        banco.queryForObject("SELECT id FROM controle_trocas WHERE id = 1 FOR UPDATE", Integer.class);
    }
}
