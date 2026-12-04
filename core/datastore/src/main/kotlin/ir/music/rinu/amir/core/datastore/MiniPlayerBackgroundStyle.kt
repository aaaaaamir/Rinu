package ir.music.rinu.amir.core.datastore

/** What the mini player is drawn over: ArchiveTune's `MiniPlayerBackgroundStyle`, plus Rinu's [BLUR]. */
enum class MiniPlayerBackgroundStyle {
    /** The theme's own surface - ArchiveTune's "Follow theme". */
    FOLLOW_THEME,
    GRADIENT,

    /**
     * The playing cover, blurred, slightly see-through so what is beneath the mini player shows past it.
     * Needs Android 12's blur; below it the theme's own surface is drawn instead, as [FOLLOW_THEME].
     */
    BLUR,
    GLOW,
    ;

    companion object {
        /** What it is until the user chooses otherwise. */
        val Default = BLUR
    }
}
