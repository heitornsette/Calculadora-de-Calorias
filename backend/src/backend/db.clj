(ns backend.db)

(def usuario (atom nil))

(def transacoes (atom '()))

(defn cadastrar-usuario [dados]
(reset! usuario dados)
@usuario)

(defn consultar-usuario []
@usuario)

(defn registrar-transacao [transacao]
(swap! transacoes conj transacao)
transacao)

(defn listar-transacoes []
@transacoes)