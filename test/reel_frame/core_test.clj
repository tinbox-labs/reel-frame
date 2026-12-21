(ns reel-frame.core-test
  (:require [clojure.test :refer [deftest is testing]]
            [reel-frame.core :as rf]))

(defn- inside? [W H {:keys [x y w h]}]
  (and (<= 0 x) (<= 0 y) (pos? w) (pos? h) (<= (+ x w) W) (<= (+ y h) H)))

(deftest landscape-photo-to-vertical
  (is (= {:x 1797 :y 0 :w 607 :h 1080} (rf/crop-box 3000 1080 :9:16 [0.7 0.5])))
  (is (= {:x 1197 :y 0 :w 607 :h 1080} (rf/crop-box 3000 1080 :9:16))))

(deftest portrait-photo
  (is (= {:x 0 :y 0 :w 1000 :h 1250} (rf/crop-box 1000 1500 :4:5 [0.5 0.0])))
  (is (= {:x 0 :y 250 :w 1000 :h 1250} (rf/crop-box 1000 1500 :4:5 [0.5 1.0])))
  (is (= {:x 0 :y 250 :w 1000 :h 1000} (rf/crop-box 1000 1500 :1:1))))

(deftest photo-already-at-ratio
  (is (= {:x 0 :y 0 :w 1080 :h 1920} (rf/crop-box 1080 1920 :9:16 [0.9 0.1])))
  (is (= {:x 0 :y 0 :w 1600 :h 900} (rf/crop-box 1600 900 :16:9))))

(deftest focal-point-corners
  (is (= {:x 0 :y 0 :w 607 :h 1080} (rf/crop-box 3000 1080 :9:16 [0.0 0.0])))
  (is (= {:x 2393 :y 0 :w 607 :h 1080} (rf/crop-box 3000 1080 :9:16 [1.0 1.0])))
  (let [b (rf/crop-box 1200 800 :1:1 [1.0 0.0])]
    (is (= {:x 400 :y 0 :w 800 :h 800} b))))

(deftest tiny-photos
  (is (= {:x 0 :y 0 :w 1 :h 1} (rf/crop-box 1 1 :1:1)))
  (let [b (rf/crop-box 1 1 :9:16)]
    (is (inside? 1 1 b)))
  (let [b (rf/crop-box 2 1 :16:9 [1.0 1.0])]
    (is (inside? 2 1 b))))

(deftest always-inside-and-ratio-close
  (doseq [W [1 2 3 7 100 640 1333 4000]
          H [1 2 5 9 100 480 1777 3000]
          r [:9:16 :4:5 :1:1 :16:9]
          f [[0.0 0.0] [0.5 0.5] [1.0 1.0] [0.13 0.87]]]
    (let [b (rf/crop-box W H r f)]
      (is (inside? W H b) (str [W H r f b])))))

(deftest large-ratio-accuracy
  (doseq [[r [rw rh]] rf/ratios
          [W H] [[4000 3000] [3000 4000] [1920 1080]]]
    (let [{:keys [w h]} (rf/crop-box W H r)]
      (is (< (Math/abs (- (/ (double w) h) (/ (double rw) rh))) 0.005)))))

(deftest custom-ratio-and-errors
  (is (= {:x 0 :y 100 :w 300 :h 200} (rf/crop-box 300 400 [3 2])))
  (is (thrown? clojure.lang.ExceptionInfo (rf/crop-box 0 100 :1:1)))
  (is (thrown? clojure.lang.ExceptionInfo (rf/crop-box 100 100 :7:3)))
  (is (thrown? clojure.lang.ExceptionInfo (rf/crop-box 100 100 :1:1 [1.5 0.5]))))

(deftest safe-area-fractions
  (is (= {:x 0.0 :y 0.08 :w 1.0 :h 0.70} (rf/safe-area)))
  (let [{:keys [y h]} (rf/safe-area)]
    (is (< (Math/abs (- 0.22 (- 1.0 y h))) 1e-9)))
  (is (= {:x 0 :y 154 :w 1080 :h 1344} (rf/safe-area-px 1080 1920))))
