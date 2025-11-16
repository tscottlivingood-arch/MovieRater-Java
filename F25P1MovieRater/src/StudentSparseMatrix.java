/*
 * On my honor, I have neither given nor received unauthorized aid.
 * Name: Tristan Livingood   Date: 2025-09-09
 */
/**
 * Orthogonal list sparse matrix for movie ratings.
 * Rows are reviewers, columns are movies. Each rating cell is cross-linked
 * to the right (row) and down (column). Row/column headers are singly-linked
 * NOTE: Implementation uses linked structures only (no arrays for storage). *
 * @author Tristan Livingood
 * @version 2025-09-09
 */
public class StudentSparseMatrix {

    /** Rating cell containing a score and row/column links. */
    private static final class RatingNode {
        int reviewer;
        int movie;
        int score;

        RatingNode right;
        RatingNode down;

        RatingNode(int r, int m, int s) {
            reviewer = r;
            movie = m;
            score = s;
            right = null;
            down = null;
        }
    }

    /** Row header (reviewer). */
    private static final class RowHeader {
        int reviewer;
        RatingNode first;
        RowHeader next;

        RowHeader(int r) {
            reviewer = r;
            first = null;
            next = null;
        }
    }

    /** Column header (movie). */
    private static final class ColHeader {
        int movie;
        RatingNode first;
        ColHeader next;

        ColHeader(int m) {
            movie = m;
            first = null;
            next = null;
        }
    }

    /** Head of the row-header list (ascending reviewer id). */
    private RowHeader rowHead;

    /** Head of the column-header list (ascending movie id). */
    private ColHeader colHead;

    /** Create an empty matrix. */
    public StudentSparseMatrix() {
        rowHead = null;
        colHead = null;
    }

    /**
     * Find a row header; create (in order) if requested.
     * @param reviewer reviewer id
     * @param create   true to create if missing; false to just search
     * @return the row header, or {@code null} if not found false
     */
    private RowHeader findRow(int reviewer, boolean create) {
        RowHeader prev = null;
        RowHeader cur = rowHead;

        while (cur != null && cur.reviewer < reviewer) {
            prev = cur;
            cur = cur.next;
        }

        if (cur != null && cur.reviewer == reviewer) {
            return cur;
        }

        if (!create) {
            return null;
        }

        RowHeader nh = new RowHeader(reviewer);

        if (prev == null) {
            nh.next = rowHead;
            rowHead = nh;
        }
        else {
            nh.next = cur;
            prev.next = nh;
        }

        return nh;
    }

    /**
     * Find a column header; create (in order) if requested.
     * @param movie  movie id
     * @param create true to create if missing; false to just search
     * @return the column header, or {@code null} 
     * if not found and {@code create==false}
     */
    private ColHeader findCol(int movie, boolean create) {
        ColHeader prev = null;
        ColHeader cur = colHead;

        while (cur != null && cur.movie < movie) {
            prev = cur;
            cur = cur.next;
        }

        if (cur != null && cur.movie == movie) {
            return cur;
        }

        if (!create) {
            return null;
        }

        ColHeader nh = new ColHeader(movie);

        if (prev == null) {
            nh.next = colHead;
            colHead = nh;
        }
        else {
            nh.next = cur;
            prev.next = nh;
        }

        return nh;
    }

    /**
     * Remove a row header if it has no ratings.
     * @param reviewer reviewer id whose header may be removed
     */
    private void maybeRemoveEmptyRow(int reviewer) {
        RowHeader prev = null;
        RowHeader cur = rowHead;

        while (cur != null && cur.reviewer != reviewer) {
            prev = cur;
            cur = cur.next;
        }

        if (cur != null && cur.first == null) {
            if (prev == null) {
                rowHead = cur.next;
            }
            else {
                prev.next = cur.next;
            }
        }
    }

    /**
     * Remove a column header if it has no ratings.
     * @param movie movie id whose header may be removed
     */
    private void maybeRemoveEmptyCol(int movie) {
        ColHeader prev = null;
        ColHeader cur = colHead;

        while (cur != null && cur.movie != movie) {
            prev = cur;
            cur = cur.next;
        }

        if (cur != null && cur.first == null) {
            if (prev == null) {
                colHead = cur.next;
            }
            else {
                prev.next = cur.next;
            }
        }
    }

    /**
     * Clear all ratings and headers.
     * @return {@code true} indicating the structure has been cleared
     */
    public boolean clear() {
        rowHead = null;
        colHead = null;
        return true;
    }

    /**
     * Insert or update a rating.
     * @param reviewer reviewer id (> 0)
     * @param movie    movie id (> 0)
     * @param score    rating in [1..10]
     * @return {@code true} if inserted or updated; 
     * {@code false} for invalid input
     */
    public boolean insert(int reviewer, int movie, int score) {
        if (reviewer <= 0 || movie <= 0 || score < 1 || score > 10) {
            return false;
        }

        RowHeader r = findRow(reviewer, true);
        ColHeader c = findCol(movie, true);

        RatingNode prevR = null;
        RatingNode curR = r.first;

        while (curR != null && curR.movie < movie) {
            prevR = curR;
            curR = curR.right;
        }

        if (curR != null && curR.movie == movie) {
            curR.score = score;
            return true;
        }

        RatingNode node = new RatingNode(reviewer, movie, score);

        if (prevR == null) {
            node.right = r.first;
            r.first = node;
        }
        else {
            node.right = curR;
            prevR.right = node;
        }

        RatingNode prevC = null;
        RatingNode curC = c.first;

        while (curC != null && curC.reviewer < reviewer) {
            prevC = curC;
            curC = curC.down;
        }

        if (prevC == null) {
            node.down = c.first;
            c.first = node;
        }
        else {
            node.down = curC;
            prevC.down = node;
        }

        return true;
    }

    /**
     * Delete one rating cell.
     * @param reviewer reviewer id
     * @param movie    movie id
     * @return {@code true} if a rating existed and 
     * was removed; {@code false} otherwise
     */
    public boolean deleteScore(int reviewer, int movie) {
        RowHeader r = findRow(reviewer, false);
        ColHeader  c = findCol(movie, false);

        if (r == null || c == null) {
            return false;
        }

        RatingNode prevR = null;
        RatingNode curR  = r.first;
        while (curR != null && curR.movie < movie) {
            prevR = curR;
            curR  = curR.right;
        }
        if (curR == null || curR.movie != movie) {
            return false;
        }
        if (prevR == null) {
            r.first = curR.right;
        }
        else {
            prevR.right = curR.right;
        }

        RatingNode prevC = null;
        RatingNode curC  = c.first;
        while (curC != null && curC.reviewer < reviewer) {
            prevC = curC;
            curC  = curC.down;
        }
        boolean removedFromColumn = false;
        if (curC != null && curC.reviewer == reviewer) {
            if (prevC == null) {
                c.first = curC.down;
            }
            else {
                prevC.down = curC.down;
            }
            removedFromColumn = true;
        }

        if (r.first == null) {
            maybeRemoveEmptyRow(reviewer);
        }
        if (c.first == null) {
            maybeRemoveEmptyCol(movie);
        }

        // success only if we unlinked from the column too
        return removedFromColumn;
    }

    /**
     * Delete an entire reviewer (row).
     * @param reviewer reviewer id
     * @return {@code true} if the reviewer existed; {@code false} otherwise
     */
    public boolean deleteReviewer(int reviewer) {
        RowHeader r = findRow(reviewer, false);

        if (r == null) {
            return false;
        }

        RatingNode cur = r.first;

        while (cur != null) {
            int movie = cur.movie;
            cur = cur.right;
            deleteScore(reviewer, movie);
        }

        maybeRemoveEmptyRow(reviewer);
        return true;
    }

    /**
     * Delete an entire movie (column).
     * @param movie movie id
     * @return {@code true} if the movie existed; {@code false} otherwise
     */
    public boolean deleteMovie(int movie) {
        ColHeader c = findCol(movie, false);

        if (c == null) {
            return false;
        }

        RatingNode cur = c.first;

        while (cur != null) {
            int reviewer = cur.reviewer;
            cur = cur.down;
            deleteScore(reviewer, movie);
        }

        maybeRemoveEmptyCol(movie);
        return true;
    }

    /**
     * Print all ratings grouped by reviewer (ascending).
     * @return formatted listing, or the empty string when there are none
     */
    public String printRatings() {
        if (rowHead == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        RowHeader r = rowHead;
        boolean firstRow = true;

        while (r != null) {
            if (r.first != null) {
                if (!firstRow) {
                    sb.append('\n');
                }
                firstRow = false;

                sb.append(r.reviewer).append(": ");

                RatingNode n = r.first;
                boolean first = true;

                while (n != null) {
                    if (!first) {
                        sb.append(' ');
                    }
                    first = false;

                    sb.append('(')
                            .append(n.movie)
                            .append(", ")
                            .append(n.score)
                            .append(')');

                    n = n.right;
                }
            }
            r = r.next;
        }

        return sb.toString();
    }

    /**
     * List all ratings for one reviewer in ascending movie order.
     * @param reviewer reviewer id
     * @return "reviewer: s1 s2 ..." or {@code null} if reviewer not present
     */
    public String listReviewer(int reviewer) {
        RowHeader r = findRow(reviewer, false);

        if (r == null) {
            return null;           // reviewer truly missing
        }

        StringBuilder sb = new StringBuilder();
        sb.append(reviewer).append(": ");
        RatingNode n = r.first;
        boolean first = true;
        while (n != null) {
            if (!first) { sb.append(' '); }
            first = false;
            sb.append(n.score);
            n = n.right;
        }
        return sb.toString();
    }

    /**
     * List all ratings for one movie in ascending reviewer order.
     * @param movie movie id
     * @return "movie: s1 s2 ..." or {@code null} if movie not present
     */
    public String listMovie(int movie) {
        ColHeader c = findCol(movie, false);

        if (c == null) {
            return null;          // movie truly missing
        }

        StringBuilder sb = new StringBuilder();
        sb.append(movie).append(": ");
        RatingNode n = c.first;
        boolean first = true;
        while (n != null) {
            if (!first) { sb.append(' '); }
            first = false;
            sb.append(n.score);
            n = n.down;
        }
        return sb.toString();
    }
    /**
     * Most-similar reviewer by average absolute difference on overlapping
     * movies. On ties, the smallest reviewer id is returned.
     * @param reviewer base reviewer id
     * @return best matching reviewer id, or -1 if none
     */
    public int mostSimilarReviewer(int reviewer) {
        RowHeader base = findRow(reviewer, false);

        if (base == null || base.first == null) {
            return -1;
        }

        int bestId = -1;
        double best = Double.MAX_VALUE;

        int rcount = 0;
        for (RowHeader t = rowHead; t != null; t = t.next) {
            rcount++;
        }
        RowHeader[] rarr = new RowHeader[rcount];
        RowHeader t = rowHead;
        for (int i = 0; i < rcount; i++) {
            rarr[i] = t;
            t = t.next;
        }

        for (int i = rcount - 1; i >= 0; i--) {
            RowHeader other = rarr[i];
            if (other.reviewer == reviewer) { continue; }
            if (other.first == null) { continue; }

            RatingNode a = base.first;
            RatingNode b = other.first;

            int overlap = 0;
            int sumAbs = 0;

            while (a != null && b != null) {
                if (a.movie == b.movie) {
                    overlap++;
                    sumAbs += Math.abs(a.score - b.score);
                    a = a.right;
                    b = b.right;
                }
                else if (a.movie < b.movie) {
                    a = a.right;
                }
                else {
                    b = b.right;
                }
            }

            if (overlap == 0) { continue; }
            double avg = (double) sumAbs / (double) overlap;

            if (avg < best) {
                best = avg;
                bestId = other.reviewer;
            }
            else if (Double.compare(avg, best) == 0
                    && other.reviewer < bestId) {
                bestId = other.reviewer;
            }
        }

        return bestId;
    }
    /**
     * Most-similar movie by average absolute difference on overlapping.     *
     * @param movie base movie id
     * @return best matching movie id, or -1 if none
     */
    public int mostSimilarMovie(int movie) {
        ColHeader base = findCol(movie, false);

        if (base == null || base.first == null) {
            return -1;
        }

        int bestId = -1;
        double best = Double.MAX_VALUE;

        int ccount = 0;
        for (ColHeader t2 = colHead; t2 != null; t2 = t2.next) {
            ccount++;
        }
        ColHeader[] carr = new ColHeader[ccount];
        ColHeader t2 = colHead;
        for (int i = 0; i < ccount; i++) {
            carr[i] = t2;
            t2 = t2.next;
        }

        for (int i = ccount - 1; i >= 0; i--) {
            ColHeader other = carr[i];

            if (other.movie == movie) { continue; }
            if (other.first == null) { continue; }

            RatingNode a = base.first;
            RatingNode b = other.first;

            int overlap = 0;
            int sumAbs = 0;

            while (a != null && b != null) {
                if (a.reviewer == b.reviewer) {
                    overlap++;
                    sumAbs += Math.abs(a.score - b.score);
                    a = a.down;
                    b = b.down;
                }
                else if (a.reviewer < b.reviewer) {
                    a = a.down;
                }
                else {
                    b = b.down;
                }
            }

            if (overlap == 0) { continue; }
            double avg = (double) sumAbs / (double) overlap;

            if (avg < best) {
                best = avg;
                bestId = other.movie;
            }
            else if (Double.compare(avg, best) == 0
                    && other.movie < bestId) {
                bestId = other.movie;
            }
        }

        return bestId;
    }
}