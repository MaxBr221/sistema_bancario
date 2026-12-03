ALTER TABLE lancamentos_contabeis
ADD COLUMN conta_bancaria_id BIGINT;

ALTER TABLE lancamentos_contabeis
ADD CONSTRAINT fk_lancamento_contas_bancarias
FOREIGN KEY (conta_bancaria_id)
REFERENCES contas_bancarias(id);