// Pohon awal. q = pertanyaan (cabang ya, cabang tidak), a = hewan.
public class AnimalKnowledge {

    public static Node initialTree() {
        return q("Apakah ia mamalia?", mammals(),
                q("Apakah ia punya tulang belakang?", otherVertebrates(), invertebrates()));
    }

    private static Node mammals() {
        Node sea = q("Apakah ukurannya lebih besar dari bus?", a("Paus"), a("Lumba-lumba"));

        Node cats = q("Apakah ia biasa dipelihara di rumah?", a("Kucing"),
                q("Apakah tubuhnya loreng (bergaris-garis)?", a("Harimau"),
                q("Apakah jantannya punya surai?", a("Singa"), a("Macan tutul"))));
        Node meatEaters = q("Apakah ia termasuk keluarga kucing?", cats,
                q("Apakah ia biasa dipelihara manusia?", a("Anjing"), a("Serigala")));

        Node farm = q("Apakah ia umumnya bertanduk?",
                q("Apakah ia mengembik?", a("Kambing"), a("Sapi")),
                q("Apakah ia biasa ditunggangi?",
                        q("Apakah ia punya punuk?", a("Unta"), a("Kuda")),
                        q("Apakah telinganya panjang?", a("Kelinci"), a("Hamster"))));

        Node wild = q("Apakah ia bisa terbang?", a("Kelelawar"),
                q("Apakah ia termasuk primata?",
                        q("Apakah ia punya ekor?", a("Monyet"), a("Orangutan")),
                q("Apakah ia punya belalai?", a("Gajah"),
                q("Apakah lehernya sangat panjang?", a("Jerapah"),
                q("Apakah tubuhnya belang hitam putih?", a("Zebra"),
                q("Apakah ia membawa anaknya di dalam kantong?", a("Kanguru"),
                q("Apakah ia punya cula?", a("Badak"), a("Rusa"))))))));

        return q("Apakah ia hidup sepenuhnya di air?", sea,
                q("Apakah makanan utamanya daging?", meatEaters,
                q("Apakah ia biasa diternakkan atau dipelihara manusia?", farm, wild)));
    }

    private static Node otherVertebrates() {
        Node birds = q("Apakah ia bisa terbang jauh?",
                q("Apakah ia burung pemangsa?",
                        q("Apakah ia aktif di malam hari?", a("Burung hantu"), a("Elang")),
                        q("Apakah ia bisa menirukan ucapan manusia?", a("Kakatua"), a("Merpati"))),
                q("Apakah ia pandai berenang?",
                        q("Apakah ia tidak bisa terbang sama sekali?", a("Penguin"), a("Bebek")),
                        q("Apakah ia lebih tinggi dari manusia?", a("Burung unta"), a("Ayam"))));

        Node fish = q("Apakah ia dikenal sebagai pemangsa besar bergigi tajam?", a("Hiu"),
                q("Apakah ia biasa dipelihara di kolam atau akuarium?", a("Ikan mas"), a("Ikan tuna")));

        Node reptiles = q("Apakah ia punya tempurung?", a("Kura-kura"),
                q("Apakah ia punya kaki?",
                        q("Apakah ia bisa mengubah warna kulitnya?", a("Bunglon"),
                        q("Apakah ia lebih besar dari manusia?", a("Buaya"), a("Cicak"))),
                        a("Ular")));

        return q("Apakah ia termasuk jenis burung atau unggas?", birds,
                q("Apakah ia termasuk jenis ikan?", fish,
                q("Apakah waktu kecil ia berupa kecebong?", a("Katak"), reptiles)));
    }

    private static Node invertebrates() {
        Node insects = q("Apakah ia menghasilkan madu?", a("Lebah"),
                q("Apakah sayapnya lebar dan berwarna-warni?", a("Kupu-kupu"),
                q("Apakah ia mengisap darah?", a("Nyamuk"), a("Semut"))));

        Node others = q("Apakah ia biasanya hidup di laut?",
                q("Apakah ia punya capit?", a("Kepiting"), a("Gurita")),
                q("Apakah kakinya delapan?", a("Laba-laba"),
                q("Apakah ia punya cangkang?", a("Siput"), a("Cacing"))));

        return q("Apakah ia serangga (berkaki enam)?", insects, others);
    }

    private static Node q(String question, Node yes, Node no) {
        return new Node(question, yes, no);
    }

    private static Node a(String animal) {
        return new Node(animal);
    }
}
