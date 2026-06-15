(ns frontend.core
  (:require [clj-http.client :as http]
            [cheshire.core :as json])
  (:gen-class))

(def api "http://localhost:3000")

(defn ler [texto]
  (println texto)
  (read-line))

(defn para-numero [valor]
  (bigdec valor))

(defn post-json [rota dados]
  (let [resposta (http/post (str api rota)
                            {:content-type :json
                             :body (json/generate-string dados)
                             :as :json})]
    (:body resposta)))

(defn get-json [rota]
  (let [resposta (http/get (str api rota)
                           {:as :json})]
    (:body resposta)))

(defn cadastrar-usuario []
  (let [altura (para-numero (ler "Altura:"))
        peso (para-numero (ler "Peso:"))
        idade (Integer/parseInt (ler "Idade:"))
        sexo (ler "Sexo:")]
    (println
      (post-json "/usuario"
                 {:altura altura
                  :peso peso
                  :idade idade
                  :sexo sexo}))))

(defn consultar-usuario []
  (println (get-json "/usuario")))

(defn registrar-alimento []
  (let [nome (ler "Nome do alimento. (digite em ingles)")
        quantidade (para-numero (ler "Quantidade em gramas:"))
        data (ler "Data no formato AAAA-MM-DD:")]
    (println
      (post-json "/alimentos"
                 {:nome nome
                  :quantidade quantidade
                  :data data}))))

(defn registrar-exercicio []
  (let [nome (ler "Nome do exercicio. (digite em ingles)")
        minutos (para-numero (ler "Tempo em minutos:"))
        data (ler "Data no formato AAAA-MM-DD:")]
    (println
      (post-json "/exercicios"
                 {:nome nome
                  :minutos minutos
                  :data data}))))

(defn consultar-extrato []
  (let [inicio (ler "Data inicial no formato AAAA-MM-DD:")
        fim (ler "Data final no formato AAAA-MM-DD:")]
    (println
      (get-json (str "/extrato?inicio=" inicio "&fim=" fim)))))

(defn consultar-saldo []
  (let [inicio (ler "Data inicial no formato AAAA-MM-DD:")
        fim (ler "Data final no formato AAAA-MM-DD:")]
    (println
      (get-json (str "/saldo?inicio=" inicio "&fim=" fim)))))

(defn menu []
  (println)
  (println "===== Calculadora de Calorias =====")
  (println "1 - Cadastrar usuario")
  (println "2 - Consultar usuario")
  (println "3 - Registrar alimento")
  (println "4 - Registrar exercicio")
  (println "5 - Consultar extrato")
  (println "6 - Consultar saldo")
  (println "0 - Sair")
  (ler "Escolha uma opcao:"))

(defn executar [opcao]
  (cond
    (= opcao "1") (cadastrar-usuario)
    (= opcao "2") (consultar-usuario)
    (= opcao "3") (registrar-alimento)
    (= opcao "4") (registrar-exercicio)
    (= opcao "5") (consultar-extrato)
    (= opcao "6") (consultar-saldo)
    :else (println "Opcao invalida")))

(defn iniciar
  ([]
   (iniciar (menu)))

  ([opcao]
   (if (= opcao "0")
     (println "Programa encerrado.")
     (do
       (executar opcao)
       (recur (menu))))))

(defn -main [& args]
  (iniciar))