(ns backend.handler
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.defaults :refer [wrap-defaults api-defaults]]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [backend.db :as db]
            [backend.calorias :as calorias]))

(defn resposta [conteudo]
  {:status 200
   :headers {"Content-Type" "application/json"}
   :body conteudo})

(defroutes app-routes
  (GET "/" [] (resposta {:mensagem "API da calculadora de calorias"}))

  (POST "/usuario" requisicao
    (let [usuario (db/cadastrar-usuario (:body requisicao))]
      (resposta {:mensagem "usuario cadastrado"
                 :usuario usuario})))
  (GET "/usuario" []
    (resposta {:usuario (db/consultar-usuario)}))

  (POST "/alimentos" requisicao
  (let [transacao (calorias/transacao-alimento (:body requisicao))]
    (db/registrar-transacao transacao)
    (resposta {:mensagem "Alimento registrado"
               :transacao transacao})))

(POST "/exercicios" requisicao
  (let [usuario (db/consultar-usuario)
        peso (:peso usuario 70M)
        transacao (calorias/transacao-exercicio (:body requisicao) peso)]
    (db/registrar-transacao transacao)
    (resposta {:mensagem "Exercicio registrado"
               :transacao transacao})))

  (GET "/transacoes" []
    (resposta {:transacoes (db/listar-transacoes)}))

  (GET "/extrato" [inicio fim]
    (let [transacoes (db/listar-transacoes)
        extrato (calorias/extrato inicio fim transacoes)]
    (resposta {:extrato extrato})))

  (GET "/saldo" [inicio fim]
  (let [transacoes (db/listar-transacoes)
        extrato (calorias/extrato inicio fim transacoes)
        saldo (calorias/saldo extrato)]
        (resposta {:saldo saldo})))

  (route/not-found "Not Found"))

(def app
  (-> app-routes
      (wrap-json-body {:keywords? true :bigdecimals? true})
      (wrap-json-response)
      (wrap-defaults
        (assoc-in api-defaults [:security :anti-forgery] false))))