/**
 * 
 *
 * On my honor, I have neither given nor received unauthorized aid.
 * Name: Tristan Livingood   Date: 2025-09-10
 * Database façade for the Movie Rater project.
 *
 * <p>This class implements the MovieRater API and delegates all work
 * to a sparse-matrix implementation that stores ratings in an orthogonal
 * list (rows = reviewers, columns = movies).</p>
 *
 * @author Tristan Livingood (tscottlivingood3)
 * @version 2025-09-10
 */
public class MovieRaterDB implements MovieRater {

    /**
     * Internal sparse matrix that holds all ratings and implements the
     * operations needed by the database API.
     */
    private final StudentSparseMatrix matrix;

    /**
     * Construct an empty movie rater database.
     */
    public MovieRaterDB() {
        matrix = new StudentSparseMatrix();
    }

    /**
     * Reinitialize the database by clearing all rows and columns.
     *
     * @return true after the clear completes
     */
    public boolean clear() {
        return matrix.clear();
    }

    /**
     * Add a score to the database. If the reviewer/movie pair already has
     * a score, update that existing score.
     *
     * @param reviewer reviewer id (must be a positive integer)
     * @param movie movie id (must be a positive integer)
     * @param score rating in the inclusive range 1 to 10
     * @return true if the score was added or updated;
     *         false if any input value is invalid
     */
    public boolean addReview(int reviewer, int movie, int score) {
        return matrix.insert(reviewer, movie, score);
    }

    /**
     * Delete the specified reviewer. This removes the entire row and all
     * associated ratings for that reviewer.
     *
     * @param reviewer reviewer id to delete
     * @return true if the reviewer existed and was removed;
     *         false if there is no such reviewer
     */
    public boolean deleteReviewer(int reviewer) {
        return matrix.deleteReviewer(reviewer);
    }

    /**
     * Delete the specified movie. This removes the entire column and all
     * associated ratings for that movie.
     *
     * @param movie movie id to delete
     * @return true if the movie existed and was removed;
     *         false if there is no such movie
     */
    public boolean deleteMovie(int movie) {
        return matrix.deleteMovie(movie);
    }

    /**
     * Delete a single rating for the given reviewer and movie pair.
     *
     * @param reviewer reviewer id of the rating to delete
     * @param movie movie id of the rating to delete
     * @return true if a rating existed and was removed;
     *         false if no such rating is present
     */
    public boolean deleteScore(int reviewer, int movie) {
        return matrix.deleteScore(reviewer, movie);
    }

    /**
     * Print all ratings grouped by reviewer in ascending reviewer id.
     * Each line has the reviewer's id followed by space-separated
     * (movie, score) pairs in ascending movie id.
     *
     * @return formatted listing, or the empty string when there are no
     *         ratings in the database
     */
    public String printRatings() {
        return matrix.printRatings();
    }

    /**
     * List all ratings for a single reviewer in ascending movie id.
     * The format is "reviewer: score score ...".
     *
     * @param reviewer reviewer id to list
     * @return formatted listing for that reviewer, or null if the
     *         reviewer does not exist or has no ratings
     */
    public String listReviewer(int reviewer) {
        return matrix.listReviewer(reviewer);
    }

    /**
     * List all ratings for a single movie in ascending reviewer id.
     * The format is "movie: score score ...".
     *
     * @param movie movie id to list
     * @return formatted listing for that movie, or null if the
     *         movie does not exist or has no ratings
     */
    public String listMovie(int movie) {
        return matrix.listMovie(movie);
    }

    /**
     * Return the index for the movie most similar to the specified one.
     * Similarity is measured by average absolute difference on overlapping
     * reviewers. On a tie, the smaller movie id is returned.
     *
     * @param movie base movie id
     * @return best matching movie id, or -1 if the movie does not exist
     *         or there are no overlapping reviewers
     */
    public int similarMovie(int movie) {
        return matrix.mostSimilarMovie(movie);
    }

    /**
     * Return the index for the reviewer most similar to the specified one.
     * Similarity is measured by average absolute difference on overlapping
     * movies. On a tie, the smaller reviewer id is returned.
     *
     * @param reviewer base reviewer id
     * @return best matching reviewer id, or -1 if the reviewer does not
     *         exist or there are no overlapping movies
     */
    public int similarReviewer(int reviewer) {
        return matrix.mostSimilarReviewer(reviewer);
    }
}