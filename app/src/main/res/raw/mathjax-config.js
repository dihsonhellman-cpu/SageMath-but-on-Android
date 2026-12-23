/* MathJax configuration bundled in APK */
MathJax = {
    tex: {
        inlineMath: [['$', '$'], ['\\\\(', '\\\\)']],
        displayMath: [['$$', '$$'], ['\\[', '\\]']],
        packages: ['base', 'ams'],
    },
    svg: {
        fontEncoding: 'UTF-8',
        scale: 1.2,
    },
    jax: ['input/tex', 'output/svg'],
    loader: {
        load: ['[tex]/ams', '[tex]/bm', '[tex]/color']
    },
    startup: {
        ready: () => {
            MathJax.startup.promise.resolve()
        }
    }
};