(ns clojusc.test-reporter
  (:require [clojure.test :as test]
            [clojure.test.check.clojure-test :as tc]
            [clojure.stacktrace :as stack]
            [clj-commons.format.exceptions :as ex]
            [clj-commons.ansi :as ansi]
            [clojusc.colours.core :as c]
            [clojusc.colours.attr :as attr])
  (:refer-clojure :exclude [test]))

(alter-var-root #'ansi/*color-enabled* (constantly true))
(def pass "✅")
(def fail "❌")
(def error "💣")
(def emoji-buffer 3)
(def term-width 80)
(def module-sep (apply str (repeat term-width \-)))
(def test-group-set (apply str (repeat term-width \=)))
(def fn-indent "  ")
(def fn-postdent " ")
(def red-b (c/colour attr/fg-red attr/bold))
(def yellow-b (c/colour attr/fg-yellow attr/bold))
(def magenta-b (c/colour attr/fg-magenta attr/bold))
(def purple-b (c/add (c/rgb 224 0 255) attr/bold))
(def orange (c/rgb 255 128 0))
(def grey (c/colour attr/fg-black attr/bold))
(def red (c/colour attr/fg-red))
(def blue (c/colour attr/fg-blue))
(def magenta (c/colour attr/fg-magenta))
(def yellow (c/colour attr/fg-yellow))
(def purple (c/rgb 160 0 255))

;; Override the :pass report type
(defmethod test/report :pass [m]
  (test/inc-report-counter :pass))

;; Override the :fail report type
(defmethod test/report :fail [m]
  (test/with-test-out
   (test/inc-report-counter :fail)
   (println fail)
   (c/print red-b "FAIL")
   (c/println orange (str " in " (test/testing-vars-str m)))
   (when (seq test/*testing-contexts*)
     (c/println grey (str "\"" (test/testing-contexts-str) "\"")))
   (when-let [message (:message m)] (println message))
   (c/print blue "expected: ")
   (print (pr-str (:expected m)))
   (c/print red "\nactual: ")
   (println (pr-str (:actual m)))))

(defmethod test/report :error [m]
  (test/with-test-out
   (test/inc-report-counter :error)
   (println error)
   (c/print purple-b "ERROR")
   (c/println purple (str " in " (test/testing-vars-str m)))
   (when (seq test/*testing-contexts*) (print (test/testing-contexts-str)))
   (when-let [message (:message m)] (println message))
   (let [actual (:actual m)]
     (if (instance? Throwable actual)
;       (stack/print-cause-trace actual test/*stack-trace-depth*)
       (ex/print-exception actual)))))

(defmethod test/report :begin-test-var [m]
  (let [mod (str fn-indent (.-sym (:var m)) fn-postdent)
        dots (apply str (repeat (- term-width (count mod) emoji-buffer) \.))]
    (c/print yellow mod)
    (c/print grey dots)))

(defmethod test/report :end-test-var [m]
  (println pass))

(defmethod test/report :begin-test-ns [m]
  (c/println yellow-b (ns-name (:ns m))))

(defmethod test/report :end-test-ns [m]
  (c/println grey (str module-sep)))

(defmethod test/report :summary [m]
  (test/with-test-out
   (println "\nRan" (:test m) "tests containing"
            (+ (:pass m) (:fail m) (:error m)) "assertions.")
   (println (:pass m) "passes, " (:fail m) "failures," (:error m) "errors.")))

(defmethod test/report ::tc/trial [m]
  ;; Handle individual trial reporting
  )

(defmethod test/report ::tc/shrunk [m]
  ;; Handle shrinking results
  )

(defmethod test/report ::tc/complete [m]
  ;; Handle shrinking results
  )