;; db.clj
;; ---------
;;Assignment 3 - Sales Order Application
;;Written by Kaila Quimson 40240746
;;Comp 348 - Fall 2025
;;due date: Novemeber 30, 2025
;; -------
;; Reads the three text files: cust.txt, prod.txt, sales.txt
;; Converting each line into Clojure data structures
;; Returning one big map that contains all the data
(ns db
  (:require [clojure.string :as str]))

;; Helper that parses integers from strings
(defn- parse-int [s]
  (Integer/parseInt (str/trim s)))

;; Helper that parses doubles from strings
(defn- parse-double [s]
  (Double/parseDouble (str/trim s)))

;; Main function that loads all three files and builds database
(defn load-db []
  ;; note: this function assumes the files are in the same folder as app.clj
  (let [;; Customers 
        ;; Expected format per line in cust.txt:
        ;; custID|name|address|phoneNumber
        cust-lines (str/split-lines (slurp "cust.txt"))
        ;; Build a map: cust-id -> {:id ... :name ... :address ... :phone ...}
        customers  (into {}
                         (for [line cust-lines
                               ;; skip completely blank lines if any
                               :when (not (str/blank? line))
                               ;; Split by "|" and trim each field
                               :let [[id name addr phone]
                                     (map str/trim (str/split line #"\|"))
                                     cid (parse-int id)]]
                           ;; Each entry is a key-value pair 
                           [cid {:id      cid
                                 :name    name
                                 :address addr
                                 :phone   phone}]))

        ;; Products
        ;; Expected format per line in prod.txt:
        ;; prodID|itemDescription|unitCost
        prod-lines (str/split-lines (slurp "prod.txt"))
        ;; Build a map: prod-id -> {:id ... :name ... :price ...}
        products   (into {}
                         (for [line prod-lines
                               :when (not (str/blank? line))
                               :let [[id desc cost]
                                     (map str/trim (str/split line #"\|"))
                                     pid   (parse-int id)
                                     price (parse-double cost)]]
                           [pid {:id    pid
                                 :name  desc
                                 :price price}]))

        ;;Sales
        ;; Expected format per line in sales.txt:
        ;; salesID|custID|prodID|itemCount
        ;; Example:
        ;; 1|1|1|3
        sales-lines (str/split-lines (slurp "sales.txt"))
        ;; Build a vector of maps:
        ;; [{:id 1 :cust-id 1 :prod-id 1 :count 3} ...]
        sales       (vec
                     (for [line sales-lines
                           :when (not (str/blank? line))
                           :let [[sid cid pid cnt]
                                 (map str/trim (str/split line #"\|"))]]
                       {:id      (parse-int sid)
                        :cust-id (parse-int cid)
                        :prod-id (parse-int pid)
                        :count   (parse-int cnt)}))]
    ;; Return the entire "database" as a single map
    {:customers customers
     :products  products
     :sales     sales}))
