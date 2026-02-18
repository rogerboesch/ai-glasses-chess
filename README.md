# AI Glasses Chess

A chess game running on Google AI Glasses (Android XR), ported from a 1982 Vectrex vector display. The original C chess engine remains completely unmodified — a new platform layer (`platform_aiglasses.c`) captures line-drawing commands into a double-buffered array, which a Kotlin/Compose Canvas renders on the glasses' projected micro-display. The phone acts as a touch controller via a second Activity.

Built with: C, JNI, Kotlin, Jetpack Compose, Android XR SDK.

---

Read full article on [LinkedIn](https://www.linkedin.com/in/rogerboesch/)