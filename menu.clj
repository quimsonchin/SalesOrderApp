;; menu.clj
;; ---------
;;Assignment 3 - Sales Order Application
;;Written by Kaila Quimson 40240746
;;Comp 348 - Fall 2025
;;due date: Novemeber 30, 2025
;; ---------
;;Shows the text-based menu
;;Calls functions to display tables (customers, products, sales)
;;Asks the user for input (customer name / product name)
;;Computes totals using the data in the database map

(ns menu
  (:require [db]))

;;helpers
(defn clear-screen []
  ;; This prints an ANSI escape code that clears the terminal screen.
  ;; It may not work in every environment, but is fine for most terminals.
  (print (str (char 27) "[2J"))
  (flush))

(defn press-enter []
  ;; Pause so user can read results, then wait for Enter, then clear.
  (println)
  (println "Press Enter to continue...")
  (flush)
  (read-line)
  (clear-screen))

;;Display table functions

(defn display-customers [database]
  ;; Print a simple listing of all customers in ascending order of ID.
  (println "Customer Table")
  (println "--------------")
  ;; (:customers database) is a map of id -> customer
  ;; (sort-by key ...) sorts map entries by their key (the ID)
  (doseq [[id c] (sort-by key (:customers database))]
    (println (:id c) "|" (:name c) "|" (:address c) "|" (:phone c))))

(defn display-products [database]
  ;; Print all products in ascending order of product ID.
  (println "Product Table")
  (println "-------------")
  (doseq [[id p] (sort-by key (:products database))]
    (println (:id p) "|" (:name p) "|" (:price p))))

(defn display-sales [database]
  ;; Print all sales, replacing customer and product IDs with their names.
  (println "Sales Table")
  (println "----------")
  ;; (:sales database) is a vector of sale maps; sort by :id (salesID)
  (doseq [s (sort-by :id (:sales database))]
    (let [;; Look up customer and product using the IDs in each sale
          cust (get (:customers database) (:cust-id s))
          prod (get (:products  database) (:prod-id s))]
      (println (:id s) "|"
               (:name cust) "|"
               (:name prod) "|"
               (:count s)))))

;;Calculation options 

(defn total-sales-for-customer [database]
  ;; Ask user for a customer name (case-sensitive).
  (print "Enter customer name (case-sensitive): ")
  (flush)
  (let [name (read-line)
        ;; Find the first customer whose :name matches input
        ;; (vals (:customers database)) transforms the map into a sequence
        ;; of customer maps, so we can filter by :name.
        customer (first (filter #(= (:name %) name)
                                (vals (:customers database))))]
    (if (nil? customer)
      ;; If no matching customer found, we treat total as 0.
      (println "Customer not found. Total: $0.00")
      (let [cid   (:id customer)
            ;; Filter sales that belong to this customer
            sales (filter #(= (:cust-id %) cid) (:sales database))
            ;; Compute the total by accumulating over each sale
            total (reduce
                    (fn [acc s]
                      (let [prod  (get (:products database) (:prod-id s))
                            price (:price prod)
                            qty   (:count s)]
                        (+ acc (* price qty))))
                    0.0
                    sales)]
        (println "Total sales for" name ":" (format "$%.2f" total))))))

(defn total-count-for-product [database]
  ;; Ask user for a product name (case-sensitive).
  (print "Enter product name (case-sensitive): ")
  (flush)
  (let [name (read-line)
        ;; Find the first product whose :name matches input
        product (first (filter #(= (:name %) name)
                               (vals (:products database))))]
    (if (nil? product)
      ;; If no matching product is found, total count is 0.
      (println "Product not found. Total count: 0")
      (let [pid   (:id product)
            ;; Filter all sales for this product
            sales (filter #(= (:prod-id %) pid) (:sales database))
            ;; Sum all :count values (itemCount) for these sales
            total (reduce (fn [acc s] (+ acc (:count s)))
                          0
                          sales)]
        (println "Total units sold for" name ":" total)))))

;; Main menu 
(defn main-menu [database]
  ;; This function runs the menu loop. It keeps repeating until the user
  ;; chooses option "6" (Exit).
  (clear-screen)
  (loop []
    (println "Sales Database Menu")
    (println "-------------------")
    (println "1. Display Customer Table")
    (println "2. Display Product Table")
    (println "3. Display Sales Table")
    (println "4. Total Sales for Customer")
    (println "5. Total Count for Product")
    (println "6. Exit")
    (print "Enter choice: ")
    (flush)
    (let [choice (read-line)]
      (case choice
        ;; For each option:
        ;;  - clear the screen
        ;;  - call the corresponding function
        ;;  - wait for Enter
        ;;  - show menu again
        "1" (do (clear-screen)
                (display-customers database)
                (press-enter)
                (recur))
        "2" (do (clear-screen)
                (display-products database)
                (press-enter)
                (recur))
        "3" (do (clear-screen)
                (display-sales database)
                (press-enter)
                (recur))
        "4" (do (clear-screen)
                (total-sales-for-customer database)
                (press-enter)
                (recur))
        "5" (do (clear-screen)
                (total-count-for-product database)
                (press-enter)
                (recur))
        "6" (println "Goodbye")
        ;; Default case: invalid input
        (do (println "Invalid choice, try again.")
            (press-enter)
            (recur))))))
