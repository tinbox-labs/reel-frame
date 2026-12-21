(ns reel-frame.core
  "Crop boxes for social video frames, kept around a focal point.")

(def ratios
  "Supported target ratios as [width height]."
  {:9:16 [9 16], :4:5 [4 5], :1:1 [1 1], :16:9 [16 9]})

(defn- check-size! [width height]
  (when-not (and (integer? width) (integer? height) (pos? width) (pos? height))
    (throw (ex-info "width and height must be positive integers"
                    {:width width :height height}))))

(defn- check-focal! [focal]
  (when-not (and (sequential? focal) (= 2 (count focal))
                 (let [[fx fy] focal] (and (number? fx) (number? fy) (<= 0 fx 1) (<= 0 fy 1))))
    (throw (ex-info "focal point must be two fractions between 0 and 1"
                    {:focal focal}))))

(defn- ratio-pair [ratio]
  (or (get ratios ratio)
      (when (and (vector? ratio) (= 2 (count ratio)) (every? pos-int? ratio)) ratio)
      (throw (ex-info "unknown ratio" {:ratio ratio :supported (keys ratios)}))))

(defn- place
  "Top-left coordinate of a box of `size` centred on fraction `f` of `total`,
  kept inside [0, total - size]."
  [f total size]
  (let [start (Math/round (double (- (* f total) (/ size 2.0))))]
    (-> start (max 0) (min (- total size)))))

(defn crop-box
  "Largest integer crop box {:x :y :w :h} inside a width x height photo that
  has the target ratio and contains the focal point as far as the photo edges
  allow. `ratio` is :9:16, :4:5, :1:1, :16:9 or a [w h] pair. `focal` is
  [fx fy] as 0..1 fractions (default [0.5 0.5])."
  ([width height ratio] (crop-box width height ratio [0.5 0.5]))
  ([width height ratio focal]
   (check-size! width height)
   (check-focal! focal)
   (let [[rw rh] (ratio-pair ratio)
         photo-wider? (> (* width rh) (* height rw))
         w (if photo-wider? (max 1 (quot (* height rw) rh)) width)
         h (if photo-wider? height (max 1 (quot (* width rh) rw)))
         w (min w width)
         h (min h height)]
     {:x (place (first focal) width w)
      :y (place (second focal) height h)
      :w w
      :h h})))

(defn safe-area
  "Caption and button safe area of a vertical 9:16 frame as fractions of the
  frame: top 8% and bottom 22% are reserved."
  []
  {:x 0.0 :y 0.08 :w 1.0 :h 0.70})

(defn safe-area-px
  "safe-area scaled to a frame of frame-w x frame-h pixels (integers)."
  [frame-w frame-h]
  (check-size! frame-w frame-h)
  (let [{:keys [x y w h]} (safe-area)
        top (Math/round (double (* y frame-h)))
        bottom (Math/round (/ (* 78.0 frame-h) 100.0))]
    {:x (Math/round (double (* x frame-w)))
     :y top
     :w (Math/round (double (* w frame-w)))
     :h (- bottom top)}))
