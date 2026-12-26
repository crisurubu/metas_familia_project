-- ============================================================
-- V4: Novos modos de meta (prazo/rateio) e lote de estorno
-- ============================================================

-- 1. Novos modos de meta na tabela metas
ALTER TABLE metas
    ADD COLUMN IF NOT EXISTS tipo_meta VARCHAR(30) NOT NULL DEFAULT 'PROGRESSIVA',
    ADD COLUMN IF NOT EXISTS data_alvo DATE NULL,
    ADD COLUMN IF NOT EXISTS frequencia VARCHAR(20) NULL,
    ADD COLUMN IF NOT EXISTS valor_dividido_por_participante BOOLEAN NOT NULL DEFAULT FALSE;

-- 2. Metadados opcionais nas linhas da meta (para parcelas por prazo/rateio)
ALTER TABLE linhas_meta
    ADD COLUMN IF NOT EXISTS descricao VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS responsavel_esperado_id UUID NULL REFERENCES usuarios(id) ON DELETE SET NULL;

-- 3. Identificador de lote de estorno na auditoria (para agrupar no Extrato Mensal)
ALTER TABLE registros_auditoria
    ADD COLUMN IF NOT EXISTS lote_estorno_id UUID NULL;

CREATE INDEX IF NOT EXISTS idx_registros_auditoria_lote_estorno
    ON registros_auditoria (lote_estorno_id)
    WHERE lote_estorno_id IS NOT NULL;