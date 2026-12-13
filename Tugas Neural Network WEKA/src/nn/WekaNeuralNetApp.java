package nn;

import java.util.Locale;
import java.util.Random;

import weka.classifiers.Evaluation;
import weka.classifiers.functions.MultilayerPerceptron;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

/**
 * Implementasi Neural Network (MultilayerPerceptron) dengan WEKA 3.8.6.
 * Menjalankan evaluasi 10-fold CV, split 70/30, prediksi sampel, dan tuning parameter.
 */
public class WekaNeuralNetApp {

    private static final String DEFAULT_DATASET = "data/iris.arff";
    private static final int SEED = 1;

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        String datasetPath = args.length > 0 ? args[0] : DEFAULT_DATASET;

        Instances data = new DataSource(datasetPath).getDataSet();
        if (data == null || data.numInstances() == 0 || data.numAttributes() < 2) {
            throw new IllegalArgumentException("Dataset invalid atau kosong: " + datasetPath);
        }
        data.setClassIndex(data.numAttributes() - 1);

        System.out.println("Dataset    : " + data.relationName());
        System.out.println("Instances  : " + data.numInstances());
        System.out.println("Attributes : " + data.numAttributes() + " (kelas: " + data.numClasses() + ")");
        System.out.println();

        // 1. Model baseline (hiddenLayers = "a", lr = 0.3, momentum = 0.2, epoch = 500)
        MultilayerPerceptron baseline = buildMlp("a", 0.3, 500);
        baseline.buildClassifier(data);
        System.out.println("=== Struktur & Bobot Model Baseline ===");
        System.out.println(baseline);

        // 2. Evaluasi 10-fold Cross-Validation
        Evaluation cv = evalCrossValidation(buildMlp("a", 0.3, 500), data, 10);
        System.out.println(cv.toSummaryString("=== 10-Fold Cross-Validation ===", false));
        System.out.println(cv.toClassDetailsString());
        System.out.println(cv.toMatrixString());

        // 3. Evaluasi Hold-out Split 70% train / 30% test + prediksi sampel
        Instances shuffled = new Instances(data);
        shuffled.randomize(new Random(SEED));
        int trainSize = (int) Math.round(shuffled.numInstances() * 0.70);
        Instances train = new Instances(shuffled, 0, trainSize);
        Instances test = new Instances(shuffled, trainSize, shuffled.numInstances() - trainSize);

        MultilayerPerceptron splitModel = buildMlp("a", 0.3, 500);
        splitModel.buildClassifier(train);
        Evaluation splitEval = new Evaluation(train);
        splitEval.evaluateModel(splitModel, test);
        System.out.println(splitEval.toSummaryString("=== Percentage Split 70% Train / 30% Test ===", false));
        System.out.println(splitEval.toMatrixString());

        System.out.println("=== Contoh Prediksi 5 Data Uji ===");
        int sampleCount = Math.min(5, test.numInstances());
        for (int i = 0; i < sampleCount; i++) {
            Instance inst = test.instance(i);
            double predIdx = splitModel.classifyInstance(inst);
            double[] dist = splitModel.distributionForInstance(inst);
            String actual = test.classAttribute().value((int) inst.classValue());
            String predicted = test.classAttribute().value((int) predIdx);
            System.out.printf("Uji #%d | Aktual: %-16s | Prediksi: %-16s (conf: %.2f%%)%n",
                    i + 1, actual, predicted, dist[(int) predIdx] * 100.0);
        }
        System.out.println();

        // 4. Tuning variasi parameter (hiddenLayers, learningRate, trainingTime)
        String[][] configs = {
            {"0", "0.3", "500"},
            {"2", "0.3", "500"},
            {"a", "0.3", "500"},
            {"6", "0.3", "500"},
            {"10", "0.3", "500"},
            {"6,3", "0.3", "500"},
            {"a", "0.1", "500"},
            {"a", "0.5", "500"},
            {"a", "0.3", "100"},
            {"a", "0.3", "300"}
        };

        System.out.println("=== Eksperimen Parameter (10-Fold Cross-Validation) ===");
        System.out.printf("%-3s %-12s %-8s %-7s %-10s %-7s %-7s%n",
                "No", "Hidden", "LR", "Epoch", "Akurasi", "Kappa", "RMSE");

        double bestAcc = -1.0;
        String bestSummary = "";
        for (int i = 0; i < configs.length; i++) {
            String hidden = configs[i][0];
            double lr = Double.parseDouble(configs[i][1]);
            int epoch = Integer.parseInt(configs[i][2]);

            Evaluation eval = evalCrossValidation(buildMlp(hidden, lr, epoch), data, 10);
            double acc = eval.pctCorrect();
            System.out.printf("%-3d %-12s %-8.2f %-7d %-10s %-7.2f %-7.4f%n",
                    i + 1, hidden, lr, epoch, String.format("%.2f%%", acc),
                    eval.kappa(), eval.rootMeanSquaredError());

            if (acc > bestAcc) {
                bestAcc = acc;
                bestSummary = String.format("Hidden=%s, LR=%.2f, Epoch=%d (Akurasi=%.2f%%, Kappa=%.2f)",
                        hidden, lr, epoch, acc, eval.kappa());
            }
        }
        System.out.println("\nKonfigurasi terbaik: " + bestSummary);

        // Sanity check dasar: model pada Iris harus jauh lebih baik dari tebakan acak
        if (cv.pctCorrect() <= 50.0 || splitEval.pctCorrect() <= 50.0) {
            throw new IllegalStateException("Sanity check gagal: akurasi terlalu rendah.");
        }
    }

    private static MultilayerPerceptron buildMlp(String hiddenLayers, double learningRate, int epochs) {
        MultilayerPerceptron mlp = new MultilayerPerceptron();
        mlp.setHiddenLayers(hiddenLayers);
        mlp.setLearningRate(learningRate);
        mlp.setMomentum(0.2);
        mlp.setTrainingTime(epochs);
        mlp.setSeed(0);
        return mlp;
    }

    private static Evaluation evalCrossValidation(MultilayerPerceptron mlp, Instances data, int folds)
            throws Exception {
        Evaluation eval = new Evaluation(data);
        eval.crossValidateModel(mlp, data, folds, new Random(SEED));
        return eval;
    }
}
