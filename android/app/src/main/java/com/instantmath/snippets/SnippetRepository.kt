package com.instantmath.snippets

import android.content.Context
import android.content.SharedPreferences

class SnippetRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("instantmath_snippets", Context.MODE_PRIVATE)

    fun getSnippets(category: Category): List<Snippet> {
        val favorites = getFavorites()
        val recents = getRecents()

        val base = when (category) {
            Category.LINEAR_ALGEBRA -> linearAlgebra()
            Category.CALCULUS -> calculus()
            Category.PROBABILITY -> probability()
            Category.DISCRETE -> discrete()
            Category.FAVORITES -> linearAlgebra() + calculus() + probability() + discrete()
        }

        val core = base.filter { category != Category.FAVORITES || favorites.contains(it.id) }
        val sorted = core.sortedByDescending { recents.indexOf(it.id).let { idx -> if (idx == -1) -10_000 else 10_000 - idx } }

        return if (category == Category.FAVORITES) {
            sorted.filter { favorites.contains(it.id) }
        } else {
            sorted
        }
    }

    fun markUsed(id: String) {
        val list = getRecents().toMutableList()
        list.remove(id)
        list.add(0, id)
        while (list.size > 12) list.removeAt(list.lastIndex)
        prefs.edit().putString("recents", list.joinToString(",")).apply()
    }

    fun toggleFavorite(id: String) {
        val set = getFavorites().toMutableSet()
        if (set.contains(id)) set.remove(id) else set.add(id)
        prefs.edit().putString("favorites", set.joinToString(",")).apply()
    }

    private fun getFavorites(): Set<String> {
        val raw = prefs.getString("favorites", "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    private fun getRecents(): List<String> {
        val raw = prefs.getString("recents", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    private fun linearAlgebra(): List<Snippet> {
        return listOf(
            Snippet("la_ax0", "Ax=0", "Ax=0"),
            Snippet("la_bx0", "Bx=0", "Bx=0"),
            Snippet("la_axb", "Ax=b", "Ax=b"),
            Snippet("la_rank", "rank( )", "rank()", -1),
            Snippet("la_ker", "ker( )", "ker()", -1),
            Snippet("la_dim", "dim( )", "dim()", -1),
            Snippet("la_im", "im( )", "im()", -1),
            Snippet("la_det", "det( )", "det()", -1),
            Snippet("la_inv", "A^{-1}", "A^{-1}"),
            Snippet("la_transpose", "A^T", "A^T"),
            Snippet("sym_imp", "=>", "=>"),
            Snippet("sym_iff", "<=>", "<=>"),
            Snippet("sym_to", "->", "->"),
            Snippet("sym_le", "<=", "<="),
            Snippet("sym_ge", ">=", ">="),
            Snippet("sym_ne", "!=", "!="),
            Snippet("sym_comma", ",", ",")
        )
    }

    private fun calculus(): List<Snippet> {
        return listOf(
            Snippet("c_fx", "f(x)=", "f(x)="),
            Snippet("c_fprime", "f'(x)", "f'(x)"),
            Snippet("c_ddx", "d/dx( )", "d/dx()", -1),
            Snippet("c_lim", "lim x-> ( )", "lim x-> ()", -1),
            Snippet("c_int", "int( ) dx", "int() dx", -5),
            Snippet("c_intab", "int_a^b( ) dx", "int_a^b() dx", -5),
            Snippet("c_sum", "sum_{k=1}^n( )", "sum_{k=1}^n()", -1),
            Snippet("sym_imp", "=>", "=>"),
            Snippet("sym_le", "<=", "<="),
            Snippet("sym_ge", ">=", ">="),
            Snippet("sym_ne", "!=", "!="),
            Snippet("sym_comma", ",", ",")
        )
    }

    private fun probability(): List<Snippet> {
        return listOf(
            Snippet("p_pa", "P(A)=", "P(A)="),
            Snippet("p_pab", "P(A|B)=", "P(A|B)="),
            Snippet("p_ex", "E[X]=", "E[X]="),
            Snippet("p_var", "Var(X)=", "Var(X)="),
            Snippet("p_cov", "Cov(X,Y)=", "Cov(X,Y)="),
            Snippet("p_norm", "X ~ N(mu,sigma^2)", "X ~ N(mu, sigma^2)"),
            Snippet("p_bin", "X ~ Bin(n,p)", "X ~ Bin(n, p)"),
            Snippet("p_pois", "X ~ Pois(lambda)", "X ~ Pois(lambda)"),
            Snippet("p_exp", "X ~ Exp(lambda)", "X ~ Exp(lambda)"),
            Snippet("sym_imp", "=>", "=>"),
            Snippet("sym_le", "<=", "<="),
            Snippet("sym_ge", ">=", ">="),
            Snippet("sym_ne", "!=", "!="),
            Snippet("sym_comma", ",", ",")
        )
    }

    private fun discrete(): List<Snippet> {
        return listOf(
            Snippet("d_forall", "forall", "forall"),
            Snippet("d_exists", "exists", "exists"),
            Snippet("d_implies", "implies", "implies"),
            Snippet("d_iff", "iff", "iff"),
            Snippet("d_and", "and", "and"),
            Snippet("d_or", "or", "or"),
            Snippet("d_not", "not", "not"),
            Snippet("d_in", "in", "in"),
            Snippet("d_subset", "subset", "subset"),
            Snippet("d_union", "union", "union"),
            Snippet("d_intersect", "intersect", "intersect"),
            Snippet("d_diff", "A\\B", "A\\B"),
            Snippet("d_card", "|A|", "|A|"),
            Snippet("sym_imp", "=>", "=>"),
            Snippet("sym_iff", "<=>", "<=>"),
            Snippet("sym_ne", "!=", "!="),
            Snippet("sym_comma", ",", ",")
        )
    }
}

