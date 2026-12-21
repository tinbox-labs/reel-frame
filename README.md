# reel-frame

Pure Clojure, no dependencies. Given a photo size, a focal point and a target ratio, `reel-frame` returns the largest integer crop box inside the photo that keeps the focal point in view. It also returns the caption/button-safe area of a vertical 9:16 frame.

```clojure
;; deps.edn
{:deps {org.clojars.truetourly/reel-frame {:mvn/version "0.1.0"}}}
```

Supported ratios: `:9:16`, `:4:5`, `:1:1`, `:16:9`, or any `[w h]` pair of positive integers.

## Example 1: crop a wide photo for a vertical reel

```clojure
(require '[reel-frame.core :as rf])

;; 3000x1080 photo, subject at 70% across and halfway down
(rf/crop-box 3000 1080 :9:16 [0.7 0.5])
;; => {:x 1797, :y 0, :w 607, :h 1080}

;; focal point defaults to the centre
(rf/crop-box 1000 1500 :1:1)
;; => {:x 0, :y 250, :w 1000, :h 1000}
```

The box always lies inside the photo. If the focal point is near an edge the box stops at the edge instead of leaving the photo. Width and height are whole pixels, so the ratio is exact only when the photo size allows it (within 1 px otherwise).

## Example 2: keep text clear of the app overlay

```clojure
(rf/safe-area)
;; => {:x 0.0, :y 0.08, :w 1.0, :h 0.7}   ; top 8% and bottom 22% reserved

(rf/safe-area-px 1080 1920)
;; => {:x 0, :y 154, :w 1080, :h 1344}
```

## Errors

Invalid sizes, focal points outside 0..1 or unknown ratios throw `ex-info` with the offending values in the data map.

## Tests

```
clojure -M:test -e "(require 'reel-frame.core-test) (clojure.test/run-tests 'reel-frame.core-test)"
```

MIT licence.

Made by the Truetourly team, who turn one listing photo into a walkthrough video: truetourly.com.
