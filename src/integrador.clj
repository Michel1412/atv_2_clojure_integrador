(ns integrador)

(def students [])

(defn clenup-system []
    (Thread/sleep 1000) ; Wait for 1 seconds before restarting
    (print (str (char 27) "[2J")) ; ANSI escape code to clear screen
    (print (str (char 27) "[;H")) ; Move cursor to top-left
    (flush)
)

(defn get-note [name]
    (print "   Nota: ")
    (flush)
    (let [note (Integer/parseInt (read-line))]
        (if (or (< note 0) (> note 100))
            (do
                (println "Nota inválida. Deve estar entre 0 e 100. Tente novamente.")
                (get-note name)
            )
            (do 
                (def student {:name name :note note})
                (def students (conj students student) )
                (println (str "Aluno " name ": sua nota foi " note ". Criado com sucesso!"))
            )
        )
    )
)

(defn add-status-field []
    (def students
        (map (fn [student]
                (let [status (if (>= (:note student) 60) "Aprovado" "Reprovado")]
                    (assoc student :status status)
                )
            ) students)
    )
)

(defn create-student []
    (clenup-system)
    (println "Criando novo aluno:")
    (print "   Nome: ")
    (flush)
    (let [name (read-line)]
        (if (not (empty? name))
            (do 
                (get-note name)
                (create-student)
            )
            (println "Saindo do cadastro de usuarios.")
        )
    )
    (add-status-field)
)

(defn get-note-avg []
    (let [
            total-notes (reduce + (map :note students))
            count (count students)
         ]
        (if (zero? count)
            0
            (/ total-notes count)
        )
    )
)

(defn generate-report []
    (clenup-system)
    (println "| ---------------------------------------- |")
    (println "| Aluno               || Nota || Status    |")
    (doseq [student students]
        (when (= "Aprovado" (:status student))
            (printf (str (format "| %-20s|" (:name student)) (format "| %-5s|" (:note student)) (format "| %-10s|" (:status student)) "\n"))
        )
    )
    (println "| ---------------------------------------- |")
    (println (format "| Media geral: %27d |" (get-note-avg)) )
    (println "| ---------------------------------------- |")
    (println "\n\nPressione Enter para continuar...")
    (read-line)
)

(defn geral-infos []
    (clenup-system)
    (println "Estatisticas gerais da turma")
    (let [
            total-students (count students)
            approved-students (count (filter #(<= 60 (:note %)) students))
            failed-students (count (filter #(> 60 (:note %)) students))
            best-student (first (sort-by (comp - :note) students))
            poor-student (first (sort-by :note students))
         ]
        (println (str "Total de alunos  : " total-students))
        (println (str "Alunos aprovados : " approved-students))
        (println (str "Alunos reprovados: " failed-students))
        (println (str "Melhor aluno     : " (:note best-student)))
        (println (str "Pior aluno       : " (:note poor-student)))
        (println (str "Media geral      : " (get-note-avg)))
    )
    (println "\n\nPressione Enter para continuar...")
    (read-line)
)

(defn get-info-by-name []
    (clenup-system)
    (println "Buscar informações por nome")
    (print "   Nome: ")
    (flush)
    (let [name (read-line)]
        (let [student (first (filter #(= (:name %) name) students))]
            (if student
                (println (str "Aluno: " (:name student) ", Nota: " (:note student)", Status: " (:status student)))
                (println "Aluno não encontrado.")
            )
        )
    )
    (println "\n\nPressione Enter para continuar...")
    (read-line)
)

(defn start-system []
    (print "=== MENU PRINCIPAL ===\n 1 - Cadastrar Alunos\n 2 - Relatório de Notas\n 3 - Estatísticas Gerais\n 4 - Busca Aluno pelo nome\n 0 - Sair\n\n Escolha uma opção: ")
    (flush)

    (let [opt (read-line)]
        (case opt
            "1" (create-student)
            "2" (generate-report)
            "3" (geral-infos)
            "4" (get-info-by-name)
            "0" (do (println "Saindo do sistema...") (System/exit 0))
            (println "Opção inválida. Tente novamente.")
        )
    )
)

(defn -main []
    (clenup-system)
    (println "Iniciando Integrador...")
    (loop []
        (start-system)
        (clenup-system)
        (recur)
    )
)