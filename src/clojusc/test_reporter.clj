(ns clojusc.test-reporter
  (:require [clojure.test :as test]
            [clojure.test.check.clojure-test :as tc]
            [clojure.stacktrace :as stack]
            [clj-commons.format.exceptions :as ex]
            [clj-commons.ansi :as ansi]
            [cuerdas.core :as str]
            [clojusc.colours.core :as c]
            [clojusc.colours.attr :as attr]
            [clojusc.test-reporter.const :as const])
  (:refer-clojure :exclude [test]))

;; Thread-safe state storage for test results
(def ^:private test-results (atom {}))
(def ^:private current-test-var (atom nil))

;; Override the :pass report type
(defmethod test/report :pass [m]
  (test/inc-report-counter :pass)
  (when-let [var @current-test-var]
    (swap! test-results #(if (contains? % var) % (assoc % var :pass)))))

;; Override the :fail report type
(defmethod test/report :fail [m]
  (test/with-test-out
   (test/inc-report-counter :fail)
   (when-let [var @current-test-var]
     (swap! test-results assoc var :fail))
   (println const/fail)
   (c/print const/red-b "FAIL")
   (c/println const/orange (str " in " (test/testing-vars-str m)))
   (when (seq test/*testing-contexts*)
     (c/println const/grey (str "\"" (test/testing-contexts-str) "\"")))
   (when-let [message (:message m)] (println message))
   (c/print const/blue "expected: ")
   (print (pr-str (:expected m)))
   (c/print const/red "\nactual: ")
   (println (pr-str (:actual m)))))

(defmethod test/report :error [m]
  (test/with-test-out
   (test/inc-report-counter :error)
   (when-let [var @current-test-var]
     (swap! test-results assoc var :error))
   (println const/error)
   (c/print const/purple-b "ERROR")
   (c/println const/purple (str " in " (test/testing-vars-str m)))
   (when (seq test/*testing-contexts*) (print (test/testing-contexts-str)))
   (when-let [message (:message m)] (println message))
   (let [actual (:actual m)]
     (if (instance? Throwable actual)
;       (stack/print-cause-trace actual test/*stack-trace-depth*)
       (ex/print-exception actual)))))

(defmethod test/report :begin-test-var [m]
  (reset! current-test-var (:var m))
  (let [mod (str const/fn-indent (.-sym (:var m)) const/fn-postdent)
        dots (apply str (repeat (- const/term-width (count mod) const/emoji-buffer) \.))]
    (c/print const/yellow mod)
    (c/print const/grey dots)))

(defmethod test/report :end-test-var [m]
  (let [var (:var m)
        result (get @test-results var)]
    (case result
      :pass (println const/pass)
      :fail :skip
      :error :skip
      (println const/unknown (prn-str {:test-name var :m m :result result})))))

(defmethod test/report :begin-test-ns [m]
  (c/println const/yellow-b (ns-name (:ns m))))

(defmethod test/report :end-test-ns [m]
  (c/println const/grey (str const/module-sep)))

(defmethod test/report :summary [m]
  (let [summary-tmpl (str "\n%(sep)s\n"
                          "Summary:\n"
                          "%(indent)s%(sub-sep)s\n"
                          "%(indent)s 🟠 %(test-count)s tests\n"
                          "%(indent)s 🟠 %(assertion-count)s assertions\n"
                          "%(indent)s%(sub-sep)s\n"
                          "%(indent)s %(p-emoji)s %(pass-count)s passes\n"
                          "%(indent)s %(f-emoji)s %(fail-count)s failures\n"
                          "%(indent)s %(e-emoji)s %(error-count)s errors.\n"
                          "%(indent)s%(sub-sep)s\n"
                          "%(indent)sSuccess: %(percent)s\n"
                          "%(sep)s\n")
        test-count (:test m)
        pass-count (:pass m)
        fail-count (:fail m)
        error-count (:error m)
        assertion-count (+ pass-count fail-count error-count)
        percent (if (zero? assertion-count)
                  "N/A"
                  (str (format "%.2f" (* 100.0 (/ pass-count assertion-count))) "%"))
        summary-data {:sep const/group-sep
                      :sub-sep (apply str (repeat 20 \-))
                      :test-count test-count
                      :assertion-count assertion-count
                      :indent const/summary-indent
                      :pass-count pass-count
                      :fail-count fail-count
                      :error-count error-count
                      :p-emoji const/pass
                      :f-emoji const/fail
                      :e-emoji const/error
                      :percent percent}]
    (c/println const/blue (str/format summary-tmpl summary-data))))

(defmethod test/report ::tc/trial [m]
  ;; Handle individual trial reporting
  )

(defmethod test/report ::tc/shrunk [m]
  ;; Handle shrinking results
  )

(defmethod test/report ::tc/complete [m]
  ;; Handle shrinking results
  )