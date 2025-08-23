(ns clojusc.test-reporter.const
  (:require [clojure.test :as test]
            [clojure.test.check.clojure-test :as tc]
            [clojure.stacktrace :as stack]
            [clj-commons.format.exceptions :as ex]
            [clj-commons.ansi :as ansi]
            [clojusc.colours.core :as c]
            [clojusc.colours.attr :as attr])
  (:refer-clojure :exclude [test]))

(def pass "✅")
(def fail "❌")
(def error "💣")
(def unknown "❔")
(def emoji-buffer 3)
(def term-width 80)
(def module-sep (apply str (repeat term-width \-)))
(def group-sep (apply str (repeat term-width \=)))
(def fn-indent "  ")
(def fn-postdent " ")
(def summary-indent "  ")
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