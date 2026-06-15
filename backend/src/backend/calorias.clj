(ns backend.calorias
  (:require [clj-http.client :as http]))

(def usda-api-key "ln20KeYbt8hToXEDpAulq01GFPADukk5CLuXd68c")

(defn nutriente-caloria? [nutriente]
  (= (:nutrientName nutriente) "Energy"))

(defn pegar-calorias [alimento]
  (let [nutrientes (:foodNutrients alimento)
        energia (first (filter nutriente-caloria? nutrientes))]
    (bigdec (or (:value energia) 0))))

(defn buscar-primeiro-alimento [nome]
  (let [resposta (http/get "https://api.nal.usda.gov/fdc/v1/foods/search"
                           {:query-params {"api_key" usda-api-key
                                           "query" nome
                                           "pageSize" "1"}
                            :as :json
                            :throw-exceptions false})]
    (first (:foods (:body resposta)))))

(defn buscar-calorias-alimento [nome quantidade]
  (try
    (let [alimento (buscar-primeiro-alimento nome)
          calorias-100g (pegar-calorias alimento)]
      (* calorias-100g (/ quantidade 100M)))
    (catch Exception e
      0M)))

(def api-ninjas-key "LASHab9WgreHkHiX26MM6RY7T3pgUE5CQOf2NBkt")

(defn buscar-calorias-exercicio [nome minutos peso]
  (try
    (let [resposta (http/get "https://api.api-ninjas.com/v1/caloriesburned"
                             {:headers {"X-Api-Key" api-ninjas-key}
                              :query-params {"activity" nome
                                             "duration" (str minutos)
                                             "weight" (str peso)}
                              :as :json
                              :throw-exceptions false})
          item (first (:body resposta))]
      (bigdec (or (:total_calories item) 0)))
    (catch Exception e
      0M)))

(defn transacao-alimento [dados]
  (let [nome (:nome dados)
        quantidade (:quantidade dados)
        data (:data dados)
        calorias (buscar-calorias-alimento nome quantidade)]
    {:tipo "ganho"
     :categoria "alimento"
     :nome nome
     :quantidade quantidade
     :data data
     :calorias calorias}))

(defn transacao-exercicio [dados peso]
  (let [nome (:nome dados)
        minutos (:minutos dados)
        data (:data dados)
        calorias (buscar-calorias-exercicio nome minutos peso)]
    {:tipo "perda"
     :categoria "exercicio"
     :nome nome
     :minutos minutos
     :data data
     :calorias calorias}))

(defn ganho? [transacao]
  (= (:tipo transacao) "ganho"))

(defn perda? [transacao]
  (= (:tipo transacao) "perda"))

(defn calcular [saldo transacao]
  (let [calorias (:calorias transacao)]
    (if (perda? transacao)
      (- saldo calorias)
      (+ saldo calorias))))

(defn saldo
  ([transacoes]
   (saldo 0M transacoes))

  ([acumulado transacoes]
   (if (empty? transacoes)
     acumulado
     (recur
       (calcular acumulado (first transacoes))
       (rest transacoes)))))

(defn dentro-do-periodo? [inicio fim transacao]
  (let [data (:data transacao)]
    (and
      (>= (compare data inicio) 0)
      (<= (compare data fim) 0))))

(defn extrato [inicio fim transacoes]
  (filter #(dentro-do-periodo? inicio fim %) transacoes))