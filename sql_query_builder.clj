(defn busca_tabela [table]
    (fn 
        ([] (str "SELECT * FROM " table))
        ([filters] (str "SELECT * FROM " table " WHERE " filters))   
        ([fields filters] (str "SELECT " fields " FROM " table " WHERE " filters))
    )
)

(defn aux_juntar_campos [acc field]
    (if (empty? acc)
        (str field)
        (str acc ", " field)
    )
)

(defn campos [fields] 
    (reduce aux_juntar_campos fields)
)

(defn formatar_valor [v]
    (cond
        (string? v) (str "\"" v "\"")
        (true? v) "true"
        (false? v) "false"
        :else (str v)
    )
)

(defn aux_operador_sql [fv] ;; fv -> field_value
    (cond
        (:igual_a fv)         (str " = " (formatar_valor (:igual_a fv)) )
        (:diferente_de fv)    (str " <> " (formatar_valor (:diferente_de fv)) )
        (:maior_que fv)       (str " > "  (formatar_valor (:maior_que fv)) )
        (:menor_que fv)       (str " < " (formatar_valor (:menor_que fv)) )
        (:em fv)              (str " IN (" (reduce aux_juntar_campos "" (map formatar_valor (:em fv)))")")
        :else (str " = " (formatar_valor (:valor fv)))
    )    
)

(defn aux_juntar_campo_valor [fv] ;; fv -> field_value
    (str (:campo fv) (aux_operador_sql fv))
)

(defn filtros [filters]
    (if (string? filters) filters (aux_juntar_campo_valor filters))
)

(defn aux_adiciona_and [acc fv] ;; fv -> field_value
    (if (empty? acc) 
        (aux_juntar_campo_valor fv)
        (if (string? fv)
            (str acc " AND " fv) ;; recebeu uma string com ORs
            (str acc " AND " (aux_juntar_campo_valor fv))
        )
    )
)

(def e_s (partial reduce aux_adiciona_and "")) 

(defn aux_adiciona_or [acc fv] ;; fv -> field_value
    (if (empty? acc) 
        (aux_juntar_campo_valor fv)
        (if (string? fv)
            (str acc ") OR (" fv) ;; recebeu uma string com ANDs
            (str acc " OR " (aux_juntar_campo_valor fv))
        )
    )
)

(defn ou_s [filters] 
    (str "(" (reduce aux_adiciona_or "" filters) ")")   
) 

(println 
    (
         (busca_tabela "usuario")
    	 (campos ["abc", "xyz"])
		 (filtros 
            (e_s [
                {:campo "nome", :igual_a "José"},
                {:campo "idade", :maior_que 20},
                {:campo "id", :em [10, 20, 30]},
                {:campo "status", :igual_a true},
                  (ou_s [
                    {:campo "camiseta", :valor "verde"}, 
                    {:campo "camiseta", :valor "azul"},
                ])
            ])
		)
	)
)