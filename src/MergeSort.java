
import java.util.Comparator;

public class MergeSort {

	// Sort songs by title
	public static Song[] sortByTitle(Song[] songs) {
		return sort(songs, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
	}

	// sort songs by artist
	public static Song[] sortByArtist(Song[] songs) {
		return sort(songs, (a, b) -> a.getArtist().compareToIgnoreCase(b.getArtist()));
	}

	// main Merge Sort method
	private static Song[] sort(Song[] songs, Comparator<Song> comparator) {

		Song[] result = songs.clone();
		Song[] temp = new Song[result.length];

		mergeSort(result, temp, 0, result.length - 1, comparator);

		return result;
	}

	// Divide the array into smaller parts
	private static void mergeSort(Song[] songs, Song[] temp, int left, int right, Comparator<Song> comparator) {

		if (left < right) {

			int middle = (left + right) / 2;

			mergeSort(songs, temp, left, middle, comparator);
			mergeSort(songs, temp, middle + 1, right, comparator);

			merge(songs, temp, left, middle, right, comparator);
		}
	}

	// merge the sorted sections
	private static void merge(Song[] songs, Song[] temp, int left, int middle, int right, Comparator<Song> comparator) {

		for (int i = left; i <= right; i++) {
			temp[i] = songs[i];
		}

		int i = left;
		int j = middle + 1;
		int k = left;

		while (i <= middle && j <= right) {

			if (comparator.compare(temp[i], temp[j]) <= 0) {
				songs[k++] = temp[i++];
			} else {
				songs[k++] = temp[j++];
			}
		}

		while (i <= middle) {
			songs[k++] = temp[i++];
		}

		while (j <= right) {
			songs[k++] = temp[j++];
		}
	}
}
