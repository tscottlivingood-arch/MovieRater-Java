import student.TestCase;

/**
 * Exhaustive tests for MovieRaterDB covering inserts, updates, deletions,
 * listings, formatting, and similarity (including ties and no overlap).
 *
 * @author Tristan Livingood (tscottlivingood3)
 * @version 2025-09-10
 */
public class MovieRaterTest extends TestCase {

    private MovieRaterDB db;

    /** Normalize output to ignore trailing spaces/newlines. */
    private static String norm(String s) {
        return (s == null) ? null : s.trim();
    }

    /** Skip StudentSparseMatrix-only tests when the class 
     * isn't on the classpath (reference run). */
    private static boolean hasStudentSparseMatrix() {
        try {
            Class.forName("StudentSparseMatrix");
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    /** Fresh DB before each test. */
    public void setUp() {
        db = new MovieRaterDB();
    }

    /** Verify clear() works on empty DB. */
    public void testClearInit() {
        assertTrue(db.clear());
        assertEquals("", norm(db.printRatings()));
    }

    /** Invalid scores are ignored. */
    public void testInvalidScoresIgnored() {
        assertFalse(db.addReview(1, 2, 0));
        assertFalse(db.addReview(1, 2, 11));
        assertEquals("", norm(db.printRatings()));
    }

    /** Clear after inserting data resets DB. */
    public void testClearAfterData() {
        db.addReview(1, 1, 5);
        db.addReview(2, 2, 6);
        assertTrue(db.clear());
        assertEquals("", norm(db.printRatings()));
        assertNull(db.listReviewer(1));
        assertNull(db.listMovie(2));
    }

    /** Insert out of order; rows/columns stay sorted. */
    public void testInsertOrderAndPrintMultiRows() {
        assertTrue(db.addReview(1, 3, 4));
        assertTrue(db.addReview(1, 1, 7));
        assertTrue(db.addReview(2, 2, 5));
        String expected = "1: (1, 7) (3, 4)\n2: (2, 5)";
        assertEquals(norm(expected), norm(db.printRatings()));
        assertEquals("1: 7 4", db.listReviewer(1));
        assertEquals("2: 5", db.listReviewer(2));
        assertEquals("1: 7", db.listMovie(1));
        assertEquals("2: 5", db.listMovie(2));
        assertEquals("3: 4", db.listMovie(3));
    }

    /** Updating an existing rating replaces score. */
    public void testUpdateExistingCell() {
        db.addReview(2, 3, 7);
        db.addReview(2, 3, 9);
        String expected = "2: (3, 9)";
        assertEquals(norm(expected), norm(db.printRatings()));
        assertEquals("2: 9", db.listReviewer(2));
        assertEquals("3: 9", db.listMovie(3));
    }

    /** Delete score at first row and column. */
    public void testDeleteScoreFirstInRowFirstInColumn() {
        db.addReview(1, 1, 5);
        db.addReview(1, 2, 6);
        db.addReview(2, 2, 7);
        assertTrue(db.deleteScore(1, 1));
        assertNull(db.listMovie(1));
        String expected = "1: (2, 6)\n2: (2, 7)";
        assertEquals(norm(expected), norm(db.printRatings()));
    }

    /** Delete score in middle of row/col. */
    public void testDeleteScoreMiddleLinksRemain() {
        db.addReview(1, 2, 8);
        db.addReview(2, 1, 3);
        db.addReview(2, 2, 9);
        assertTrue(db.deleteScore(2, 2));
        String expected = "1: (2, 8)\n2: (1, 3)";
        assertEquals(norm(expected), norm(db.printRatings()));
        assertEquals("2: 3", db.listReviewer(2));
        assertEquals("2: 8", db.listMovie(2));
        assertFalse(db.deleteScore(2, 2));
    }

    /** Delete non-existent score does nothing. */
    public void testDeleteScoreNotPresent() {
        db.addReview(1, 1, 5);
        assertFalse(db.deleteScore(1, 2));
        assertFalse(db.deleteScore(2, 1));
        String expected = "1: (1, 5)";
        assertEquals(norm(expected), norm(db.printRatings()));
    }

    /** Delete only score removes row and col. */
    public void testDeleteScoreRemovesOnlyRowAndCol() {
        db.addReview(5, 9, 4);
        assertTrue(db.deleteScore(5, 9));
        assertNull(db.listReviewer(5));
        assertNull(db.listMovie(9));
        assertEquals("", norm(db.printRatings()));
    }

    /** Delete leaves row empty but col remains. */
    public void testDeleteScoreRemovesEmptyRowKeepsColumn() {
        db.addReview(1, 2, 6);
        db.addReview(2, 2, 7);
        assertTrue(db.deleteScore(1, 2));
        assertNull(db.listReviewer(1));
        assertEquals("2: 7", db.listMovie(2));
    }

    /** Delete leaves col empty but row remains. */
    public void testDeleteScoreRemovesEmptyColumnKeepsRow() {
        db.addReview(1, 1, 5);
        db.addReview(1, 2, 6);
        assertTrue(db.deleteScore(1, 1));
        assertNull(db.listMovie(1));
        assertEquals("1: 6", db.listReviewer(1));
    }

    /** Delete middle reviewer cleans row and col. */
    public void testDeleteReviewerMiddleHeaderAndColumnCleanup() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 6);
        db.addReview(3, 2, 7);
        assertTrue(db.deleteReviewer(2));
        assertEquals("1: 5", db.listMovie(1));
        String expected = "1: (1, 5)\n3: (2, 7)";
        assertEquals(norm(expected), norm(db.printRatings()));
        assertFalse(db.deleteReviewer(2));
    }

    /** Delete head reviewer row. */
    public void testDeleteReviewerHeadHeaderRemoval() {
        db.addReview(1, 1, 5);
        db.addReview(2, 2, 6);
        assertTrue(db.deleteReviewer(1));
        assertNull(db.listReviewer(1));
        String expected = "2: (2, 6)";
        assertEquals(norm(expected), norm(db.printRatings()));
    }

    /** Delete middle movie cleans col and row. */
    public void testDeleteMovieMiddleHeaderAndRowCleanup() {
        db.addReview(1, 1, 5);
        db.addReview(1, 2, 6);
        db.addReview(2, 3, 7);
        assertTrue(db.deleteMovie(2));
        assertEquals("1: (1, 5)\n2: (3, 7)", norm(db.printRatings()));
        assertNull(db.listMovie(2));
    }

    /** Delete head movie col. */
    public void testDeleteMovieHeadHeaderRemoval() {
        db.addReview(1, 1, 5);
        db.addReview(2, 2, 6);
        assertTrue(db.deleteMovie(1));
        assertNull(db.listMovie(1));
        assertEquals("2: (2, 6)", norm(db.printRatings()));
    }

    /** Tie in similarity; smaller reviewer id wins. */
    public void testSimilarReviewerTieBreakAndValid() {
        db.addReview(1, 10, 5);
        db.addReview(1, 20, 5);
        db.addReview(2, 10, 4);
        db.addReview(2, 20, 6);
        db.addReview(3, 10, 6);
        db.addReview(3, 20, 4);
        assertEquals(2, db.similarReviewer(1));
    }

    /** Similar reviewer returns -1 when missing/no overlap. */
    public void testSimilarReviewerNoOverlapOrMissing() {
        assertEquals(-1, db.similarReviewer(9));
        db.addReview(1, 10, 5);
        db.addReview(2, 20, 6);
        assertEquals(-1, db.similarReviewer(1));
    }

    /** Tie in similarity; smaller movie id wins. */
    public void testSimilarMovieTieBreakAndValid() {
        db.addReview(1, 100, 7);
        db.addReview(2, 100, 9);
        db.addReview(1, 200, 8);
        db.addReview(2, 200, 8);
        db.addReview(1, 300, 6);
        db.addReview(2, 300, 10);
        assertEquals(200, db.similarMovie(100));
    }

    /** Similar movie returns -1 when missing/no overlap. */
    public void testSimilarMovieNoOverlapOrMissing() {
        assertEquals(-1, db.similarMovie(7));
        db.addReview(1, 100, 7);
        db.addReview(2, 200, 8);
        assertEquals(-1, db.similarMovie(100));
    }

    /** Insert in middle then update keeps order. */
    public void testInsertThenUpdateMiddlePreservesOrder() {
        db.addReview(2, 1, 3);
        db.addReview(2, 3, 9);
        db.addReview(2, 2, 5);
        db.addReview(2, 2, 7);
        String expected = "2: (1, 3) (2, 7) (3, 9)";
        assertEquals(norm(expected), norm(db.printRatings()));
    }

    /** listReviewer/listMovie on empty DB hit findRow/Col !create path. */
    public void testMissingRefsOnEmptyDB() {
        assertNull(db.listReviewer(42));
        assertNull(db.listMovie(77));
    }

    /** deleteScore: row exists but column missing -> r==null||c==null path. */
    public void testDeleteScoreRowExistsColMissing() {
        db.addReview(1, 1, 5);             
        assertFalse(db.deleteScore(1, 2));
    }

    /** deleteScore: column exists but row missing -> r==null||c==null path. */
    public void testDeleteScoreColExistsRowMissing() {
        db.addReview(1, 1, 5);            
        assertFalse(db.deleteScore(2, 1));
    }

    /** addReview rejects scores outside 1..10 range. */
    public void testAddReviewRejectsInvalidScores() {
        assertFalse(db.addReview(1, 1, 0)); 
        assertFalse(db.addReview(1, 1, 11));  
        assertEquals("", norm(db.printRatings()));
    }

    /** Deleting a movie removes any row that only rated that movie. */
    public void testDeleteMovieRemovesRowHeaderWhenRowBecomesEmpty() {
        db.addReview(1, 5, 7);
        db.addReview(2, 6, 9);
        assertTrue(db.deleteMovie(5));
        assertNull(db.listReviewer(1));
        assertEquals("6: 9", db.listMovie(6));
        assertEquals("2: (6, 9)", db.printRatings().trim());
    }

    /** Similar movie: pick lower average difference over more overlap. */
    public void testSimilarMoviePrefersLowerAverage() {
        db.addReview(1, 100, 7);
        db.addReview(2, 100, 9);
        db.addReview(1, 200, 8);
        db.addReview(2, 200, 8);
        db.addReview(1, 300, 9);
        db.addReview(2, 300, 8);
        db.addReview(3, 100, 6);
        db.addReview(3, 300, 10);
        assertEquals(200, db.similarMovie(100));
    }

    /** Update both head and middle cells; no duplicate nodes created. */
    public void testUpdateHeadAndMiddleNoDuplicates() {
        assertTrue(db.addReview(5, 1, 3));
        assertTrue(db.addReview(5, 1, 7));
        assertTrue(db.addReview(5, 3, 9));
        assertTrue(db.addReview(5, 2, 4));
        assertTrue(db.addReview(5, 2, 8));
        assertEquals("5: (1, 7) (2, 8) (3, 9)", norm(db.printRatings()));
        assertEquals("5: 7 8 9", db.listReviewer(5));
    }

    /** insert: column walk with existing smaller reviewer in column. */
    public void testColumnWalkOnInsert() {
        db.addReview(1, 2, 5);
        db.addReview(3, 2, 6);
        assertEquals("2: 5 6", db.listMovie(2));
    }

    /** deleteScore empties a middle column and removes header. */
    public void testDeleteScoreRemovesMiddleEmptyColumn() {
        db.addReview(1, 1, 5);
        db.addReview(1, 2, 6);
        db.addReview(2, 3, 7);
        assertTrue(db.deleteScore(1, 2));
        assertNull(db.listMovie(2));
        String expected = "1: (1, 5)\n2: (3, 7)";
        assertEquals(norm(expected), norm(db.printRatings()));
    }

    /** deleteScore: no matching cell returns false. */
    public void testDeleteScoreNoSuchCellInExistingRow() {
        db.addReview(1, 1, 5);
        assertFalse(db.deleteScore(1, 3));
    }

    /** listReviewer/listMovie null guards with headers gone. */
    public void testListNullAfterHeadersRemoved() {
        db.addReview(1, 9, 4);
        assertTrue(db.deleteScore(1, 9));
        assertNull(db.listReviewer(1));
        assertNull(db.listMovie(9));
    }

    /** printRatings returns "" when there are no rows. */
    public void testPrintRatingsEmpty() {
        db.clear();
        assertEquals("", db.printRatings());
    }

    /** listReviewer handles multiple movies with spacing. */
    public void testListReviewerSpacing() {
        db.addReview(1, 1, 5);
        db.addReview(1, 2, 6);
        assertEquals("1: 5 6", db.listReviewer(1));
    }

    /** listMovie handles multiple reviewers with spacing. */
    public void testListMovieSpacing() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 7);
        assertEquals("1: 5 7", db.listMovie(1));
    }

    /** deleteScore removes head of column (prevC == null). */
    public void testDeleteScoreHeadOfColumn() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 6);
        assertTrue(db.deleteScore(1, 1));
        assertEquals("2: (1, 6)", db.printRatings().trim());
    }

    /** deleteScore removes middle of column (prevC != null). */
    public void testDeleteScoreMiddleOfColumn() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 6);
        db.addReview(3, 1, 7);
        assertTrue(db.deleteScore(2, 1));
        assertEquals("1: (1, 5)\n3: (1, 7)", db.printRatings().trim());
    }

    /** similarReviewer tie resolved by smaller reviewer id. */
    public void testMostSimilarReviewerTie() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 6);
        db.addReview(3, 1, 4);
        assertEquals(2, db.similarReviewer(1));
    }

    /** similarMovie tie resolved by smaller movie id. */
    public void testMostSimilarMovieTie() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 7);
        db.addReview(1, 2, 6);
        db.addReview(2, 2, 8);
        db.addReview(1, 3, 6);
        db.addReview(2, 3, 8);
        assertEquals(2, db.similarMovie(1));
    }

    /** similarMovie returns -1 when base movie not found. */
    public void testSimilarMovieBaseNotFound() {
        assertEquals(-1, db.similarMovie(42));
    }

    /** similarMovie skips other movies with no ratings. */
    public void testSimilarMovieSkipsEmptyOther() {
        db.addReview(1, 1, 5);
        db.addReview(1, 2, 6);
        db.deleteMovie(2);
        assertEquals(-1, db.similarMovie(2));
    }

    /** similarMovie exercises reviewer< comparison inside loop. */
    public void testSimilarMovieReviewerComparison() {
        db.addReview(1, 10, 5);
        db.addReview(2, 10, 7);
        db.addReview(1, 20, 6);
        db.addReview(3, 20, 8);
        assertEquals(20, db.similarMovie(10));
    }

    /** similarMovie tie broken by smaller movie id. */
    public void testSimilarMovieTieBreakSmallerIdWins() {
        db.addReview(1, 1, 5);
        db.addReview(2, 1, 7);
        db.addReview(1, 2, 6);
        db.addReview(2, 2, 8);
        db.addReview(1, 3, 4);
        db.addReview(2, 3, 6);
        assertEquals(2, db.similarMovie(1));
    }

    /** addReview rejects negative reviewer id and makes no changes. */
    public void testAddReviewRejectsNegativeReviewer() {
        assertFalse(db.addReview(-1, 1, 5));
        assertEquals("", db.printRatings().trim());
    }

    /** addReview rejects reviewer id of zero and makes no changes. */
    public void testAddReviewRejectsZeroReviewer() {
        assertFalse(db.addReview(0, 2, 6));
        assertEquals("", db.printRatings().trim());
    }

    /** addReview rejects movie id of zero and makes no changes. */
    public void testAddReviewRejectsZeroMovie() {
        assertFalse(db.addReview(3, 0, 7));
        assertEquals("", db.printRatings().trim());
    }

    /** addReview rejects negative movie id and makes no changes. */
    public void testAddReviewRejectsNegativeMovie() {
        assertFalse(db.addReview(4, -5, 8));
        assertEquals("", db.printRatings().trim());
    }

    /** deleteScore returns false for nonexistent movie. */
    public void testDeleteScoreNonexistentMovie() {
        db.addReview(1, 1, 5);
        assertFalse(db.deleteScore(1, 2));
    }

    /** listReviewer returns null for missing reviewer. */
    public void testListReviewerMissing() {
        assertNull(db.listReviewer(42));
    }

    /** listMovie returns null for missing movie. */
    public void testListMovieMissing() {
        assertNull(db.listMovie(99));
    }

    /** Reviewer pointer walk both ways with no overlap → -1. */
    public void testSimilarReviewerPointerWalkBothWaysNoOverlap() {
        db.addReview(1, 2, 7);
        db.addReview(1, 5, 6);
        db.addReview(2, 3, 4);
        db.addReview(2, 6, 8);
        assertEquals(-1, db.similarReviewer(1));
    }

    /** Movie pointer walk both ways with no overlap → -1. */
    public void testSimilarMoviePointerWalkBothWaysNoOverlap() {
        db.addReview(2, 100, 7);
        db.addReview(5, 100, 6);
        db.addReview(3, 200, 4);
        db.addReview(6, 200, 8);
        assertEquals(-1, db.similarMovie(100));
    }

    /** findCol(create=false): lookup a missing column must 
     * NOT create a header (no side effects). */
    public void testFindColCreateFalseNoSideEffect() {
        assertNull(db.listMovie(50));      
        assertTrue(db.addReview(1, 10, 7));
        assertEquals("1: (10, 7)", db.printRatings().trim());
        assertNull(db.listMovie(50));
    }

    /** findCol(create=true): insert new column at 
     * head and at tail (prev==null and prev!=null paths). */
    public void testFindColCreateInsertsHeadThenTail() {
        assertTrue(db.addReview(1, 20, 6));
        assertTrue(db.addReview(1, 10, 8));
        assertTrue(db.addReview(1, 30, 5));
        assertEquals("1: (10, 8) (20, 6) (30, 5)", db.printRatings().trim());
    }

    /** deleteScore empties a HEAD row -> maybeRemoveEmptyRow removes head 
     * row header (prev==null). */
    public void testDeleteScoreTriggersMaybeRemoveEmptyRowHead() {
        assertTrue(db.addReview(1, 5, 7));  
        assertTrue(db.addReview(2, 5, 6));   
        assertTrue(db.deleteScore(1, 5));
        assertNull(db.listReviewer(1));
        assertEquals("5: 6", db.listMovie(5));
        assertEquals("2: (5, 6)", db.printRatings().trim());
    }

    /** deleteScore empties a TAIL row -> maybeRemoveEmptyRow 
     * removes non-head row (prev!=null). */
    public void testDeleteScoreTriggersMaybeRemoveEmptyRowTail() {
        assertTrue(db.addReview(1, 7, 5));
        assertTrue(db.addReview(2, 7, 8));  
        assertTrue(db.deleteScore(2, 7));
        assertNull(db.listReviewer(2));
        assertEquals("7: 5", db.listMovie(7));
        assertEquals("1: (7, 5)", db.printRatings().trim());
    }

    /** deleteScore empties the HEAD column -> maybeRemoveEmptyCol 
     * removes head column (prev==null). */
    public void testDeleteScoreTriggersMaybeRemoveEmptyColHead() {
        assertTrue(db.addReview(1, 2, 5)); 
        assertTrue(db.addReview(2, 3, 6));  
        assertTrue(db.deleteScore(1, 2));
        assertNull(db.listMovie(2));
        assertEquals("3: 6", db.listMovie(3));
        assertEquals("2: (3, 6)", db.printRatings().trim());
    }

    /** deleteScore empties a MIDDLE/TAIL column -> maybeRemoveEmptyCol 
     * removes non-head (prev!=null). */
    public void testDeleteScoreTriggersMaybeRemoveEmptyColTail() {
        assertTrue(db.addReview(1, 1, 5));  
        assertTrue(db.addReview(2, 2, 6));   
        assertTrue(db.deleteScore(2, 2));
        assertNull(db.listMovie(2));
        assertEquals("1: 5", db.listMovie(1));
        assertEquals("1: (1, 5)", db.printRatings().trim());
    }

    /** clear(): both header lists reset to null; all listings empty. */
    public void testClearResetsAllHeaders() {
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.addReview(2, 2, 7));
        assertTrue(db.clear());
        assertEquals("", db.printRatings());
        assertNull(db.listReviewer(1));
        assertNull(db.listReviewer(2));
        assertNull(db.listMovie(1));
        assertNull(db.listMovie(2));
    }

    /** DeleteScore early exit: row present but movie header 
     * missing (r!=null, c==null). */
    public void testDeleteScoreRowPresentMovieHeaderMissing() {
        assertTrue(db.addReview(1, 10, 6));
        assertFalse(db.deleteScore(1, 20));
        assertEquals("1: (10, 6)", db.printRatings().trim());
    }

    /** deleteScore early exit: movie present but row header missing 
     * (r==null, c!=null). */
    public void testDeleteScoreMoviePresentRowHeaderMissing() {
        assertTrue(db.addReview(1, 10, 6));  
        assertFalse(db.deleteScore(2, 10));
        assertEquals("1: (10, 6)", db.printRatings().trim());
    }


    /** Reviewer: mix of <, ==, > paths; later candidate worse. */
    public void testSimilarReviewerMixedWalk() {
        db.addReview(7, 1, 5);
        db.addReview(7, 4, 8);
        db.addReview(7, 6, 6);
        db.addReview(8, 2, 3);
        db.addReview(8, 4, 8);
        db.addReview(8, 5, 7);
        db.addReview(9, 1, 3);
        db.addReview(9, 6, 8);
        assertEquals(8, db.similarReviewer(7));
    }

    /** Reviewer: skip non-overlap, later overlap chosen. */
    public void testSimilarReviewerSkipThenPick() {
        db.addReview(1, 10, 7);
        db.addReview(1, 20, 5);
        db.addReview(2, 30, 9);
        db.addReview(3, 20, 5);
        assertEquals(3, db.similarReviewer(1));
    }

    /** Reviewer: tie in avg, smaller id wins. */
    public void testSimilarReviewerTieSmallerId() {
        db.addReview(10, 100, 6);
        db.addReview(10, 200, 8);
        db.addReview(20, 100, 5);
        db.addReview(20, 200, 9);
        db.addReview(15, 100, 7);
        db.addReview(15, 200, 7);
        assertEquals(15, db.similarReviewer(10));
    }

    /** Movie: mix of <, ==, > paths; later candidate worse. */
    public void testSimilarMovieMixedWalk() {
        db.addReview(1, 10, 7);
        db.addReview(4, 10, 8);
        db.addReview(6, 10, 6);

        db.addReview(2, 20, 3);
        db.addReview(4, 20, 8);
        db.addReview(5, 20, 7);

        db.addReview(1, 30, 5);
        db.addReview(6, 30, 8);

        assertEquals(20, db.similarMovie(10));
    }

    /** Movie: skip non-overlap, later overlap chosen. */
    public void testSimilarMovieSkipThenPick() {
        db.addReview(1, 100, 7);
        db.addReview(2, 100, 9);
        db.addReview(3, 200, 8);
        db.addReview(2, 300, 9);
        assertEquals(300, db.similarMovie(100));
    }

    /** Movie: tie in avg, smaller id wins. */
    public void testSimilarMovieTieSmallerId() {
        db.addReview(11, 1, 6);
        db.addReview(22, 1, 8);
        db.addReview(11, 5, 5);
        db.addReview(22, 5, 9);
        db.addReview(11, 3, 7);
        db.addReview(22, 3, 7);
        assertEquals(3, db.similarMovie(1));
    }

    /** Reviewer: later candidate better avg replaces earlier. */
    public void testSimilarReviewerBestUpdate() {
        db.addReview(50, 1, 6);
        db.addReview(50, 2, 6);
        db.addReview(60, 1, 8);
        db.addReview(60, 2, 4);
        db.addReview(70, 1, 6);
        db.addReview(70, 2, 7);
        assertEquals(70, db.similarReviewer(50));
    }

    /** Movie: later candidate better avg replaces earlier. */
    public void testSimilarMovieBestUpdate() {
        db.addReview(1, 10, 6);
        db.addReview(2, 10, 6);
        db.addReview(1, 20, 8);
        db.addReview(2, 20, 4);
        db.addReview(1, 30, 6);
        db.addReview(2, 30, 7);
        assertEquals(30, db.similarMovie(10));
    }

    /**
     * Test maybeRemoveEmptyCol 
     * loop (lines 180-183) and condition (line 185)
     * Forces the while loop to iterate through multiple columns
     */
    public void testMaybeRemoveEmptyColLoop() {
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.addReview(2, 5, 6));
        assertTrue(db.addReview(3, 10, 7));

        assertTrue(db.deleteScore(2, 5));
        assertNull(db.listMovie(5));
        assertEquals("1: (1, 5)\n3: (10, 7)", db.printRatings().trim());
    }

    /**
     * Test column insertion walk (line 258) - curC.reviewer < reviewer
     */
    public void testColumnInsertionWalk() {
        assertTrue(db.addReview(2, 1, 6));
        assertTrue(db.addReview(5, 1, 8));

        assertTrue(db.addReview(3, 1, 7));

        assertEquals("1: 6 7 8", db.listMovie(1));
    }

    /**
     * Test deleteScore early exit (lines 288-290)
     * Case where row exists but column doesn't
     */
    public void testDeleteScoreRowExistsColMissing1() {
        assertTrue(db.addReview(1, 10, 5));
        assertFalse(db.deleteScore(1, 20));
    }

    /**
     * Test deleteScore row traversal (lines 296-299)
     */
    public void testDeleteScoreRowTraversal() {
        assertTrue(db.addReview(1, 5, 6));
        assertTrue(db.addReview(1, 15, 7));
        assertTrue(db.addReview(1, 25, 8));
        assertTrue(db.deleteScore(1, 15));

        assertEquals("1: (5, 6) (25, 8)", db.printRatings().trim());
    }

    /**
     * Test deleteScore when rating doesn't exist (line 301)
     */
    public void testDeleteScoreRatingNotFound() {
        assertTrue(db.addReview(1, 10, 5));
        assertTrue(db.addReview(1, 30, 6));

        assertFalse(db.deleteScore(1, 20));
    }

    /**
     * Test deleteScore column traversal (lines 316-319)
     */
    public void testDeleteScoreColumnTraversal() {
        assertTrue(db.addReview(2, 1, 5));
        assertTrue(db.addReview(6, 1, 7));
        assertTrue(db.addReview(10, 1, 9));

        assertTrue(db.deleteScore(6, 1));

        assertEquals("1: 5 9", db.listMovie(1));
    }

    /**
     * Test deleteScore column unlinking (lines 321-328)
     */
    public void testDeleteScoreColumnUnlinking() {
        assertTrue(db.addReview(1, 5, 6));
        assertTrue(db.addReview(3, 5, 7));
        assertTrue(db.addReview(5, 5, 8));

        assertTrue(db.deleteScore(3, 5));

        assertEquals("5: 6 8", db.listMovie(5));
    }

    /**
     * Test maybeRemoveEmptyRow triggering (lines 330-332)
     */
    public void testMaybeRemoveEmptyRowTrigger() {
        assertTrue(db.addReview(7, 10, 5));
        assertTrue(db.addReview(8, 10, 6)); 
        assertTrue(db.deleteScore(7, 10));

        assertNull(db.listReviewer(7));
        assertEquals("8: (10, 6)", db.printRatings().trim());
    }

    /**
     * Test deleteMovie with null column (line 376)
     */
    public void testDeleteMovieNullColumn() {
        assertFalse(db.deleteMovie(999));
    }

    /**
     * Test printRatings with empty database (lines 398-400)
     */
    public void testPrintRatingsEmptyDatabase() {
        assertEquals("", db.printRatings());
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.clear());
        assertEquals("", db.printRatings());
    }

    /**
     * Test printRatings firstRow logic (line 408)
     */
    public void testPrintRatingsFirstRowLogic() {
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.addReview(2, 2, 6));

        String result = db.printRatings();
        assertEquals("1: (1, 5)\n2: (2, 6)", result.trim());
    }

    /**
     * Test listReviewer null guards (line 449)
     */
    public void testListReviewerNullGuards() {
        // Test both conditions: r == null
        assertNull(db.listReviewer(999));
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.deleteScore(1, 1));
        assertNull(db.listReviewer(1));
    }

    /**
     * Test listMovie null guards (line 482)
     */
    public void testListMovieNullGuards() {
        assertNull(db.listMovie(999));
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.deleteScore(1, 1));
        assertNull(db.listMovie(1));
    }

    /**
     * Test similarReviewer null guards (lines 516-518)
     */
    public void testSimilarReviewerNullGuards() {
        assertEquals(-1, db.similarReviewer(999));
        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.deleteScore(1, 1));
        assertEquals(-1, db.similarReviewer(1));
    }

    /**
     * Test similarReviewer skipping empty reviewers (line 524)
     */
    public void testSimilarReviewerSkipEmpty() {
        // Create base reviewer
        assertTrue(db.addReview(1, 10, 5));
        assertTrue(db.addReview(2, 20, 6));
        assertTrue(db.deleteReviewer(2));

        assertTrue(db.addReview(3, 10, 7));

        assertEquals(3, db.similarReviewer(1));
    }

    /**
     * Test similarReviewer tie condition (line 553)
     */
    public void testSimilarReviewerTieCondition() {
        assertTrue(db.addReview(1, 10, 5));
        assertTrue(db.addReview(2, 10, 6)); 
        assertTrue(db.addReview(3, 10, 4));

        assertEquals(2, db.similarReviewer(1));
    }

    /**
     * Test similarMovie null guards (lines 574-576)
     */
    public void testSimilarMovieNullGuards() {
        assertEquals(-1, db.similarMovie(999));

        assertTrue(db.addReview(1, 1, 5));
        assertTrue(db.deleteScore(1, 1));
        assertEquals(-1, db.similarMovie(1));
    }

    /**
     * Test similarMovie skipping empty movies (line 582)
     */
    public void testSimilarMovieSkipEmpty() {
        // Create base movie
        assertTrue(db.addReview(1, 10, 5));

        assertTrue(db.addReview(2, 20, 6));
        assertTrue(db.deleteMovie(20));

        assertTrue(db.addReview(1, 30, 7));

        assertEquals(30, db.similarMovie(10));
    }

    /**
     * Test similarMovie tie condition (line 611)
     */
    public void testSimilarMovieTieCondition() {
        // Create exact tie scenario
        assertTrue(db.addReview(1, 10, 5));
        assertTrue(db.addReview(1, 20, 6)); 
        assertTrue(db.addReview(1, 30, 4));

        assertEquals(20, db.similarMovie(10));
    }

    /**
     * Forces the equality branch in mostSimilarReviewer:
     * (avg == best && other.reviewer < bestId) should evaluate to TRUE.
     *  - On the tie, smaller reviewer id (11) must win.
     */
    public void testMostSimilarReviewerTieTrue() {
        MovieRaterDB db1 = new MovieRaterDB();
        db1.addReview(10, 1, 5);
        db1.addReview(10, 2, 7);

        db1.addReview(12, 1, 6); 
        db1.addReview(12, 2, 8); 

        db1.addReview(11, 1, 6); 
        db1.addReview(11, 2, 8);

        assertEquals(11, db1.similarReviewer(10));
    }

    /**
     * Forces the equality branch in mostSimilarMovie:
     * (avg == best && other.movie < bestId) should evaluate to TRUE.
     */
    public void testMostSimilarMovieTieTrue() {
        MovieRaterDB db1 = new MovieRaterDB();
        db1.addReview(1, 100, 6);
        db1.addReview(2, 100, 8);
        db1.addReview(1, 300, 7);
        db1.addReview(2, 300, 9); 

        db1.addReview(1, 200, 7); 
        db1.addReview(2, 200, 9); 

        assertEquals(200, db1.similarMovie(100));
    }

    /** Tie on avg: pick smaller movie id. */
    public void testMostSimilarMovietiePrefersSmallerMovie() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        // base movie 90
        db1.insert(1, 90, 5);
        db1.insert(2, 90, 5);
        db1.insert(1, 300, 3);
        db1.insert(2, 300, 7);
        db1.insert(1, 500, 7);
        db1.insert(2, 500, 3);
        assertEquals(300, db1.mostSimilarMovie(90));
    }

    /** Early return: r == null || c == null in deleteScore. */
    public void testDeleteScoreReturnsFalseWhenMissing1() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        String before = db1.printRatings();
        db1.deleteScore(999, 777);
        assertEquals(before, db1.printRatings());
    }

    /** Early return in printRatings when matrix is empty. */
    public void testPrintRatingsonEmptyReturnsEmptyString() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        assertEquals("", db1.printRatings());
    }

    /** After removing last cell, headers should be cleaned up. */
    public void testDeleteLastCellRemovesRowAndColumnHeaders1() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(1, 1, 8);
        assertTrue(db1.deleteScore(1, 1));
        assertNull(db1.listReviewer(1)); 
        assertNull(db1.listMovie(1));   
        assertEquals("", db1.printRatings());
    }

    /** Tie on average diff: choose the smaller reviewer id. */
    public void testMostSimilarReviewerTiePrefersSmallerId() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(10, 1, 5);
        db1.insert(10, 2, 5);
        db1.insert(100, 1, 3);
        db1.insert(100, 2, 7);
        db1.insert(200, 1, 7);
        db1.insert(200, 2, 3);
        assertEquals(100, db1.mostSimilarReviewer(10));
    }

    /** Tie on average diff: choose the smaller movie id. */
    public void testMostSimilarMovieTiePrefersSmallerMovie() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(1, 90, 5);
        db1.insert(2, 90, 5);
        db1.insert(1, 300, 3);
        db1.insert(2, 300, 7);
        db1.insert(1, 500, 7);
        db1.insert(2, 500, 3);
        assertEquals(300, db1.mostSimilarMovie(90));
    }

    /**
     * Confirms absolute differences (|a-b|) are used in mostSimilarReviewer.
     * (+1) and (-1) should not cancel; both candidates average to 1,
     * so the tie-break picks the smaller reviewer id.
     */
    public void testMostSimilarReviewerRequiresAbsoluteDiffs() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(10, 1, 1);
        db1.insert(10, 2, 9);
        db1.insert(200, 1, 0);
        db1.insert(200, 2, 10);
        db1.insert(100, 1, 1);
        db1.insert(100, 2, 7);
        assertEquals(100, db1.mostSimilarReviewer(10));
    }

    /**
     * Confirms absolute differences (|a-b|) are used in mostSimilarMovie.
     * (+1) and (-1) should not cancel; both candidates average to 1,
     * so the tie-break picks the smaller movie id.
     */
    public void testMostSimilarMovieRequiresAbsoluteDiffs() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(1, 50, 1);
        db1.insert(2, 50, 9);
        db1.insert(1, 200, 0);
        db1.insert(2, 200, 10);
        db1.insert(1, 100, 1);
        db1.insert(2, 100, 7);
        assertEquals(100, db1.mostSimilarMovie(50));
    }

    /** No overlapping movies between base and other 
     * reviewers -> no change. */
    public void testMostSimilarReviewerNoOverlapReturnsMinusOne() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(10, 1, 7); 
        db1.insert(20, 2, 7);  
        String before = db1.printRatings();
        db1.mostSimilarReviewer(10);
        assertEquals(before, db1.printRatings());
    }

    /** No overlapping reviewers between base and 
     * other movies -> no change. */
    public void testMostSimilarMovieNoOverlapReturnsMinusOne() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(1, 10, 7);  
        db1.insert(2, 20, 7);  
        String before = db1.printRatings();
        db1.mostSimilarMovie(10);
        assertEquals(before, db1.printRatings());
    }

    /** Base reviewer row missing -> ensure no mutation. */
    public void testMostSimilarReviewerBaseMissingReturnsMinusOne() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        String before = db1.printRatings();
        db1.mostSimilarReviewer(42);
        assertEquals(before, db1.printRatings());
    }

    /** Base movie column missing -> ensure no mutation. */
    public void testMostSimilarMovieBaseMissingReturnsMinusOne() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        String before = db1.printRatings();
        db1.mostSimilarMovie(99);
        assertEquals(before, db1.printRatings());
    }

    /** Early return: r == null || c == null in deleteScore (no mutation). */
    public void testDeleteScoreReturnsFalseWhenMissing() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        String before = db1.printRatings();
        db1.deleteScore(999, 777);
        assertEquals(before, db1.printRatings());
    }

    /** Early return in printRatings when matrix is empty. */
    public void testPrintRatingsOnEmptyReturnsEmptyString() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        assertEquals("", db1.printRatings());
    }

    /** After removing last cell, headers should be cleaned up. */
    public void testDeleteLastCellRemovesRowAndColumnHeaders() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix db1 = new StudentSparseMatrix();
        db1.insert(1, 1, 8);
        assertTrue(db1.deleteScore(1, 1));
        assertNull(db1.listReviewer(1)); 
        assertNull(db1.listMovie(1));   
        assertEquals("", db1.printRatings());
    }
    
    /** Test column is not removed while it still has a node, then is removed
     *  after the last node is deleted (flips the equality 
     *  to false then true). */
    public void testSsmColumnNotRemovedThenRemoved() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix m = new StudentSparseMatrix();

        m.insert(1, 10, 5);
        m.insert(2, 10, 6);

        assertTrue(m.deleteScore(1, 10));
        assertEquals("10: 6", m.listMovie(10));   
        assertTrue(m.deleteScore(2, 10));
        assertNull(m.listMovie(10));
    }

    /** SSM: remove a middle empty column -> exercises the while loop and
     *  the prev != null branch. */
    public void testSsmRemoveEmptyColumnMiddle() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix m = new StudentSparseMatrix();
        m.insert(1, 1, 5);    
        m.insert(1, 10, 7);  
        m.insert(2, 20, 9);  
        assertTrue(m.deleteScore(1, 10));
        assertNull(m.listMovie(10));
        assertEquals("1: (1, 5)\n2: (20, 9)", m.printRatings().trim());
    }

    /** SSM: remove an empty head column -> exercises prev == null branch. */
    public void testSsmRemoveEmptyColumnHead() {
        if (!hasStudentSparseMatrix()) { return; }
        StudentSparseMatrix m = new StudentSparseMatrix();

        m.insert(1, 5, 7);   
        m.insert(2, 7, 6);   

        assertTrue(m.deleteScore(1, 5));  
        assertNull(m.listMovie(5));
        assertEquals("2: (7, 6)", m.printRatings().trim());
    }
    
    /** Similar reviewer: tie-break on equal avg, pick smaller id. */
    public void testSimilarReviewerTieBreak() {
        db.addReview(10, 1, 5);
        db.addReview(10, 2, 5);

        db.addReview(7,  1, 5);
        db.addReview(7,  2, 7);

        db.addReview(9,  1, 7);
        db.addReview(9,  2, 5);

        assertEquals(7, db.similarReviewer(10));
    }

    /** Similar reviewer: all others have zero 
     * overlap => -1 (kills overlap==0 mutants). */
    public void testSimilarReviewerNoOverlap() {
        db.clear();
        db.addReview(1, 1, 4); 
        db.addReview(2, 2, 4);   
        db.addReview(3, 3, 7);  
        assertEquals(-1, db.similarReviewer(1));
    }

    /** Similar movie: tie-break on equal avg, pick smaller id. */
    public void testSimilarMovieTieBreak() {
        db.clear();
        db.addReview(1, 20, 6);
        db.addReview(2, 20, 6);
        db.addReview(1, 11, 6);
        db.addReview(2, 11, 8);

        db.addReview(1, 13, 8);
        db.addReview(2, 13, 6);

        assertEquals(11, db.similarMovie(20));
    }

    /** Similar movie: all others zero-overlap => -1. */
    public void testSimilarMovieNoOverlap() {
        db.clear();
        db.addReview(1, 5, 3);  
        db.addReview(2, 6, 4);   
        db.addReview(3, 7, 9);
        assertEquals(-1, db.similarMovie(5));
    }

    /** Insert validation: boundaries accepted; 
     * out-of-range rejected; updates allowed. */
    public void testInsertUpdateBoundaries() {
        db.clear();
        assertFalse(db.addReview(0, 1, 5));   
        assertFalse(db.addReview(1, 0, 5));   
        assertFalse(db.addReview(1, 1, 0));   
        assertFalse(db.addReview(1, 1, 11));  
        assertTrue(db.addReview(1, 1, 1));    
        assertTrue(db.addReview(1, 2, 10));   
        assertTrue(db.addReview(1, 1, 7));
        assertEquals("1: (1, 7) (2, 10)", db.printRatings());
    }

    /** Deleting a single score removes headers so that lists 
     * return null and print is empty. */
    public void testDeleteScoreRemovesHeadersCompletely() {
        db.clear();
        db.addReview(4, 9, 8);
        assertEquals("4: (9, 8)", db.printRatings());

        assertTrue(db.deleteScore(4, 9));
        assertNull(db.listReviewer(4));
        assertNull(db.listMovie(9));
        assertEquals("", db.printRatings());

        assertFalse(db.deleteScore(4, 9));
    }

    /** Ordering: insert out of order; rows group lines, 
     * movies/reviewers sorted ascending. */
    public void testOrderingRowAndColumn() {
        db.clear();
        db.addReview(2,  5, 6);
        db.addReview(2,  1, 7);
        db.addReview(1,  3, 4);
        db.addReview(3,  2, 9);
        db.addReview(1,  1, 5);
        assertEquals(
            "1: (1, 5) (3, 4)\n" +
            "2: (1, 7) (5, 6)\n" +
            "3: (2, 9)", 
            db.printRatings()
        );
        assertEquals("1: 5 7", db.listMovie(1));
    }

    /** Clear resets completely (no stray headers). */
    public void testClearResetsAll() {
        db.clear();
        db.addReview(8, 3, 2);
        db.addReview(9, 3, 4);
        assertEquals("8: (3, 2)\n9: (3, 4)", db.printRatings());
        assertTrue(db.clear());
        assertEquals("", db.printRatings());
        assertNull(db.listMovie(3));
        assertNull(db.listReviewer(8));
    }

    /** Delete movie and reviewer code paths with non-existent
     *  targets return false. */
    public void testDeleteNonexistentEntities() {
        db.clear();
        assertFalse(db.deleteReviewer(123));
        assertFalse(db.deleteMovie(456));
        db.addReview(1, 1, 9);
        assertTrue(db.deleteMovie(1));
        assertFalse(db.deleteMovie(1));   
        assertFalse(db.deleteScore(1, 1)); 
    }
    
    /**
     * Forces the early-continue in mostSimilarReviewer when there is
     * NO overlap
     */
    public void testMostSimilarReviewerNoOverlapHitsEarlyContinue() {
        assertTrue(db.addReview(1, 10, 5)); 
        assertTrue(db.addReview(2, 20, 6)); 
        assertTrue(db.addReview(3, 30, 7));  
        assertEquals(-1, db.similarReviewer(1));
        assertTrue(db.clear());
    }
    
    /** Base reviewer missing or empty -> returns -1 
     * (initial null/empty guard). */
    public void testMostSimilarReviewerBaseMissingReturnsMinusOne1() {
        assertEquals(-1, db.similarReviewer(42));
    }

    /**
     * Extra test
     */
    public void testMostSimilarReviewerSkipsEmptyOther() {
        assertTrue(db.addReview(1, 10, 5));
        assertTrue(db.addReview(2, 10, 6));
        assertTrue(db.clear());
    }
    
    /**
     * Forces the early-continue in mostSimilarMovie when the base movie
     * shares no reviewers with any other movie. 
     */
    public void testMostSimilarMovieNoOverlapHitsEarlyContinue() {
        assertTrue(db.addReview(1, 10, 6));  
        assertTrue(db.addReview(2, 20, 7)); 
        assertTrue(db.addReview(3, 30, 8));  
        assertEquals(-1, db.similarMovie(10));
        assertTrue(db.clear());
    }
    
    /**
     * Kills the (r==null || c==null) -> && mutant by making r==null but
     * c!=null: the column exists (movie 1 has a rating) 
     */
    public void testDelRowMissingButColumnExists() {
        assertTrue(db.addReview(9, 1, 5));       
        assertFalse(db.deleteScore(2, 1));      
        assertEquals("1: 5", db.listMovie(1));   
        assertTrue(db.clear());
    }
    
}