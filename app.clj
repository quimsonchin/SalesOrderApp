;; app.clj
;;---------
;;Assignment 3 - Sales Order Application
;;Written by Kaila Quimson 40240746
;;Comp 348 - Fall 2025
;;due date: Novemeber 30, 2025
;; -------
;; Loads all the data from the three text files into memory (db/load-db)
;; Starts the menu loop (menu/main-menu) and passes the database into it

(ns app
  (:require [db]
            [menu]))

;; Load the entire database once at program startup.
;; everything gets put in memory.
(def database (db/load-db))

;; Start the menu loop with the loaded data.
(menu/main-menu database)
