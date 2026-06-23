public final class JobCopy {
    private JobCopy() {}

    public static Job[] deepCopy(Job[] source) {
        Job[] copy = new Job[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].copy();
        }
        return copy;
    }

    public static boolean sameProcessData(Job[] left, Job[] right) {
        if (left.length != right.length) {
            return false;
        }
        for (int i = 0; i < left.length; i++) {
            if (!left[i].sameProcessData(right[i])) {
                return false;
            }
        }
        return true;
    }
}
