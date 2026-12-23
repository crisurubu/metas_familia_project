-- ============================================================
-- V2: Rede de Parceiros e Convites via WhatsApp
-- ============================================================

-- 1. Relacionamento de Parceria entre usuários (estilo amigos)
CREATE TABLE parcerias (
                           id UUID PRIMARY KEY,
                           solicitante_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                           destinatario_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                           status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE', -- 'PENDENTE', 'ACEITA', 'RECUSADA'
                           criado_em TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                           atualizado_em TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                           CHECK (solicitante_id <> destinatario_id),
                           UNIQUE (solicitante_id, destinatario_id)
);

-- 2. Convites com token único (para enviar link pelo WhatsApp)
CREATE TABLE convites (
                          id UUID PRIMARY KEY,
                          token VARCHAR(64) NOT NULL UNIQUE,
                          remetente_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                          telefone_destino VARCHAR(20),
                          email_destino VARCHAR(160),
                          meta_id UUID REFERENCES metas(id) ON DELETE CASCADE, -- opcional: preenchido se vier de uma meta
                          status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE', -- 'PENDENTE', 'ACEITO', 'RECUSADO', 'EXPIRADO'
                          expira_em TIMESTAMPTZ NOT NULL,
                          criado_em TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                          CHECK (telefone_destino IS NOT NULL OR email_destino IS NOT NULL)
);

-- Índices para buscas rápidas
CREATE INDEX idx_parcerias_solicitante ON parcerias(solicitante_id);
CREATE INDEX idx_parcerias_destinatario ON parcerias(destinatario_id);
CREATE INDEX idx_convites_token ON convites(token);
CREATE INDEX idx_convites_remetente ON convites(remetente_id);