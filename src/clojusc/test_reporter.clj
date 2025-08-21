(ns clojusc.test-reporter
  (:require [clojure.test :as test]
            [clojure.stacktrace :as stack]
            [clj-commons.format.exceptions :refer [print-exception]])
  (:refer-clojure :exclude [test]))

;; Override the :pass report type
(defmethod test/report :pass [m]
  (test/inc-report-counter :pass)
    (print (pr-str (:message m)) " ✓"))

;; Override the :fail report type
(defmethod test/report :fail [m]
  (test/with-test-out
   (test/inc-report-counter :fail)
   (println "\nFAIL in" (test/testing-vars-str m))
   (when (seq test/*testing-contexts*) (println (test/testing-contexts-str)))
   (when-let [message (:message m)] (println message))
   (println "expected:" (pr-str (:expected m)))
   (println "  actual:" (pr-str (:actual m)))))

(defmethod test/report :error [m]
  (test/with-test-out
   (test/inc-report-counter :error)
   (println "\nERROR in" (test/testing-vars-str m))
   (when (seq test/*testing-contexts*) (println (test/testing-contexts-str)))
   (when-let [message (:message m)] (println message))
   (println "expected:" (pr-str (:expected m)))
   (print "  actual: ")
   (let [actual (:actual m)]
     (if (instance? Throwable actual)
       (stack/print-cause-trace actual test/*stack-trace-depth*)
       (print-exception actual)))))

(defmethod test/report :begin-test-var [m]
  (println "Starting test:" (:var m)))

(defmethod test/report :end-test-var [m]
  (println "Finished test:" (:var m)))

(defmethod test/report :begin-test-ns [m]
  (println "Starting ns:" (:var m)))

(defmethod test/report :end-test-ns [m]
  (println "Finished ns:" (:var m)))

(defmethod test/report :summary [m]
  (test/with-test-out
   (println "\nRan" (:test m) "tests containing"
            (+ (:pass m) (:fail m) (:error m)) "assertions.")
   (println (:pass m) "passes, " (:fail m) "failures," (:error m) "errors.")))
