package io.stampii.www.stampii;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

public class ScannerActivity extends AppCompatActivity {
    private TextView banner;
    private Button scan_btn;
    private Button complete;
    private Button otherStories;
    private Button instructions;
    private Button map_btn;
    private ImageView image1;
    private ImageView image2;
    private ImageView image3;
    private ImageView image4;
    private ImageView image5;
    private ImageView image6;
    private ImageView image7;
    private ImageView image8;
    private ImageView image9;
    private ImageView[] images;
    private String uid;
    private FirebaseDatabase database;
    private DatabaseReference myRef;
    private DatabaseReference chinatownRef;
    private DatabaseReference storyRef;
    private boolean[] checkedInStates;
    final Context context = this;
    private EditText result;

    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);
        final Activity activity = this;


        image1 = (ImageView) findViewById(R.id.imageView1);
        image2 = (ImageView) findViewById(R.id.imageView2);
        image3 = (ImageView) findViewById(R.id.imageView3);
        image4 = (ImageView) findViewById(R.id.imageView4);
        image5 = (ImageView) findViewById(R.id.imageView5);
        image6 = (ImageView) findViewById(R.id.imageView6);
        image7 = (ImageView) findViewById(R.id.imageView7);
        image8 = (ImageView) findViewById(R.id.imageView8);
        image9 = (ImageView) findViewById(R.id.imageView9);
        images  = new ImageView[]{image1, image2, image3, image4, image5, image6, image7, image8, image9};

        /* Used to determine if a pop-up should appear once you click on the badge */
        checkedInStates = new boolean[9];

        complete = (Button) findViewById(R.id.buttonFinal);
        instructions = (Button) findViewById(R.id.instructionsButton);
        banner = (TextView) findViewById(R.id.textView2);


        scan_btn = (Button) findViewById(R.id.scan_btn);
        otherStories = (Button) findViewById(R.id.otherStories);
        map_btn = (Button) findViewById(R.id.map_btn);
        uid = user.getUid();
        database = database = FirebaseDatabase.getInstance();
        // Sets  up a key in the root, users
        myRef = database.getReference("users").child(user.getUid());
        chinatownRef = database.getReference("campaigns").child("yvrchinatown");
        storyRef = chinatownRef.child("UserStories");

        // Loads initial badges
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int counter = 0;
                for(ImageView image : images) {
                    boolean checkedIn = dataSnapshot.hasChild(image.getTag().toString());
                    if(checkedIn) {
                        image.setColorFilter(null);

                        // Sets what is clickable
                        int tag = Integer.parseInt(image.getTag().toString());
                        checkedInStates[tag] = true;

                        // Used to check if all 9 badges have been collected
                        counter++;
                    }
                }
                if(counter == 9) {
                    complete.setVisibility(VISIBLE);
                    otherStories.setVisibility(VISIBLE);
                    banner.setVisibility(INVISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }}
        );

        /* Sets the badges to grey scale */
        startBlackWhite();

        scan_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IntentIntegrator integrator = new IntentIntegrator(activity);
                integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE_TYPES);
                integrator.setPrompt("Scan");
                integrator.setCameraId(0);
                integrator.setCaptureActivity(CaptureActivity.class);
                integrator.setBeepEnabled(false);
                integrator.setBarcodeImageEnabled(false);
                integrator.initiateScan();
            }
        });

        map_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), MapsActivity.class));
            }
        });
    }

    /**
     * Adds the scanned barcode to the database under the current user's profile, indicating
     * whether they have visited a particular location (location's 0-8).
     * @param result
     */
    private void checkIn(IntentResult result) {

        try {
            if (result.getContents().equals("clear")) {
                myRef.child("0").removeValue();
                myRef.child("1").removeValue();
                myRef.child("2").removeValue();
                myRef.child("3").removeValue();
                myRef.child("4").removeValue();
                myRef.child("5").removeValue();
                myRef.child("6").removeValue();
                myRef.child("7").removeValue();
                myRef.child("8").removeValue();

                complete.setVisibility(GONE);
                otherStories.setVisibility(GONE);
                banner.setVisibility(VISIBLE);
            }
        } catch(NumberFormatException ex) {
            // error handling
        }

        // Sets up the time value to put as the key
        Calendar cal = Calendar.getInstance();
        Date date=cal.getTime();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

        // Sets up the value for the reference in the root node
        String formattedDate=dateFormat.format(date);

        // Designates the data to put under the user
        HashMap map = new HashMap();
        map.put(result.getContents(), formattedDate);
        int tag = Integer.parseInt(result.getContents());

        // Sets clickable
        checkedInStates[tag] = true;

        myRef.updateChildren(map);

        /**
         * Updates the application by getting a new snapshot of the database.
         */
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int counter = 0;
                for (ImageView image : images) {
                    boolean checkedIn = dataSnapshot.hasChild(image.getTag().toString());
                    if (checkedIn) {
                        image.setColorFilter(null);

                        // Sets what is clickable
                        int tag = Integer.parseInt(image.getTag().toString());
                        checkedInStates[tag] = true;

                        // Used to check if all 9 badges have been collected
                        counter++;
                    }
                }
                if (counter == 9) {
                    complete.setVisibility(VISIBLE);
                    otherStories.setVisibility(VISIBLE);
                    banner.setVisibility(INVISIBLE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }}
        );
    }

    /**
     * Creates a key value pair in Firebase with the details of where the user has been
     * @param requestCode
     * @param resultCode
     * @param data
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if(result != null){
            if(result.getContents() == null) {
                Toast.makeText(this, "You cancelled the scanning", Toast.LENGTH_LONG).show();
            }
            else {
                Toast.makeText(this, "New story unlocked! Click on the badge for the story.", Toast.LENGTH_LONG).show();
                checkIn(result);
            }
        }
        else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    /**
     * Support method for startBlackWhite
     * @param v
     */
    public static void  setLocked(ImageView v) {
        ColorMatrix matrix = new ColorMatrix();
        matrix.setSaturation(0);  //0 means grayscale
        ColorMatrixColorFilter cf = new ColorMatrixColorFilter(matrix);
        v.setColorFilter(cf);
    }

    /**
     * Initializes B&W
     */
    public void startBlackWhite() {
        for(ImageView image : images) {
            setLocked(image);
        }
    };

    /**
     * Phnom Penh
     * @param v
     */
    public void showInfoDialogOne(View v) {
        if (checkedInStates[0]) {
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.chicken);
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("Phnom Penh");
            alert.setMessage("In 1975, Cambodia was facing a genocide from the ruling Khmer Rouge regime. A young woman, fearing for her life, boarded a boat to Vietnam which capsized before it could reach its destination. Luckily, a Vietnamese fisherman was nearby, and rescued the young woman along with 13 others. The man and woman quickly fell in love, and decided to start a life together further from Cambodia, in Canada. The woman continues to bring the food of her peoples infused with the culture of her husband to their Cambodian-Vietnamese restauarant, Phnom Penh. Their vibrant culture shines through especially in one of their signature twists on an American favourite: chicken wings!");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).setView(image);
            alert.create().show();
        }
    }

    /**
     * Sun Yat-Sen Free
     * @param v
     */
    public void showInfoDialogTwo(View v) {
        if (checkedInStates[1]) {
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.otter);
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("The villainous otter!");
            alert.setMessage("In November 2018, the koi fish of the Sun Yat-San Chinese gardens suddenly started disappearing. It was soon discovered that the fish (some which were over 5 decades old) were being feasted upon by a wild river otter which snuck into the gardens from the Fraser River. The 3 koi fish that survived were transported to the Vancouver Aquarium. An online article from the Georgia had 67% of people identifying themselves as being on team otter.");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).setView(image);
            alert.create().show();
        }
    }

    /**
     * Sun Yat-Sen Paid
     * @param v
     */
    public void showInfoDialogThree(View v) {

        if (checkedInStates[2]) {
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("Two Gardens, One Pond");
            alert.setMessage("The gardens are named in honour of Dr. Sun Yat-Sen, a nationalist leader who is considered the \"father of modern China.\" The attribution is not arbitrary, as it emphasizes his connection with Vancouver. While traveling the world to raise awareness of, and funding for, the Chinese nationalist movement, Sun Yat-Sen stayed in Vancouver on three different occasions for extended periods. At the time, there was a significant presence of Chinese nationalists in British Columbia, who helped finance the Xinhai Revolution that overthrew the Qing Dynasty in 1911. Sun Yat Sen subsequently became the first president of the Republic of China.\n" +
                    "\n" +
                    "The Dr. Sun Yat-Sen Park and Dr. Sun Yat-Sen Classical Chinese Garden are two separate entities, linked by the artificial pond. While the Dr. Sun Yat-Sen Classical Chinese Garden is all of the above, the Dr. Sun Yat-Sen Park is a public park built in a Chinese style, with mostly North American materials.");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            });
            alert.create().show();
        }

    }

    /**
     * Newtown Bakery
     * @param v
     */
    public void showInfoDialogFour(View v) {
        if (checkedInStates[3]) {
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.porkbun);
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("The Chinatown Staple - BBQ Pork Steamed Bun");
            alert.setMessage("Since opening in 1980, this flagship store has sold over 5 million of these buns since opening their doors. They sell them at just under $3, making it the perfect grab and go delicacy. They're actually immensely famous, ask any Asian you know if they've tried one ;)");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).setView(image);
            alert.create().show();
        }


    }

    /**
     * The Chinese Canadian War History
     * @param v
     */
    public void showInfoDialogFive(View v) {
        if (checkedInStates[4]) {
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.porkbun);
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("The history of Chinese Canadians in Wartime");
            alert.setMessage("From the time Chinese first arrived in British Columbia in 1858 until 1874, they were like any other migrants: they occupied lower paid jobs. While people of Caucasian descent were paid $2 a day, the Chinese accepted $1.35 a day for the same work.\n" +
                    "\n" +
                    "However, Chinese were also treated different than any other immigrants in two important ways: they were forbidden to vote until after WWII, and they were subjected to a head tax.\n" +
                    "\n" +
                    "The Chinese were always considered “heathens” and by 1875  the government declared, “Chinese of the Province of British Columbia may not make application to have their names inserted in any list of voters and are disqualified from voting at any elections.”\n" +
                    "\n" +
                    "A decade later, in 1885 the Chinese became prey to a head tax.  The head tax was designed to discourage Chinese from entering Canada. The tax started at $50, and less than four decades later (1903) had risen to $500 per person, a fortune at that time.\n" +
                    "\n" +
                    "When World War I was declared in 1914, approximately 200 Chinese volunteered for the Canadian Army.  Marjorie Wong in her book, The Dragon and the Maple Leaf,  listed some of the men from British Columbia, including two brothers from Shuswap area: Wee Hong Louie and Wee Tan Louie.  The widow of Wee Tan donated his helmet to the Chinese Canadian Military Museum which is on display.\n" +
                    "\n" +
                    "Following the end of the first war, returning Chinese veterans continued to face racial intolerance as well as unemployment.\n" +
                    "\n" +
                    "The greatest indignity was the passage of the 1923 Immigration Act, also known as the Chinese Exclusion Act.  It was the only legislation targeting a specific ethnic group: It effectively barred Chinese from Canada.\n" +
                    "\n" +
                    "At the start of the World War II, a few Chinese volunteered for the Canadian Army.  They were accepted and when the war moved to Hong Kong, more Chinese volunteered.\n" +
                    "\n" +
                    "However, the air force and navy at first did not accept anyone of Chinese descent due to their internal policy. But that policy was eventually overturned as the war moved to the Pacific Theatre and Chinese were considered useful.\n" +
                    "\n" +
                    "By that time, conscription was a big topic in Chinatown.  Heated debates took place in church halls between various groups and organizations.  “Should Chinese men and women volunteer or wait until the government called their names?”\n" +
                    "\n" +
                    "Those who wanted to volunteer argued that if Chinese wanted to be considered first class citizens, they needed to demonstrate their commitment to Canada.\n" +
                    "\n" +
                    "Those who were opposed volunteering replied, “Look at what the government has done to us.  Why should we fight for a country that doesn’t want us?”\n" +
                    "\n" +
                    "In what amounted to a vote, the patriotic Chinese won the day.\n" +
                    "\n" +
                    "They volunteered in all three branches of the armed forces and some were even seconded to the British forces.  They fought on land, sea and air and some made the supreme sacrifice.\n" +
                    "\n" +
                    "At the end of the war, in 1947, the infamous Chinese Exclusion Act was finally repealed.  In the same year, the first Canadian citizenship ceremony for Chinese was held at the Commodore Cabaret in Vancouver with some 400 in attendance.  Chinese were finally allowed to vote in the provincial election of 1949, followed by federal election the same year.\n" +
                    "\n" +
                    "The return of the franchise also meant the professionally trained could take their place alongside their Caucasian colleagues. Chinese could now be recognized as doctors, lawyers and engineers. This meant these men and women could now provide a stable future for their children and in turn, change the economic landscape in the Chinese Canadian community forever.\n" +
                    "\n" +
                    "Now in the second decade of the new century, today’s Canadian Forces count among its members various ethnic group — including Chinese in the campaign in Afghanistan – who are making their contribution to Canada." +
                    "\n" +
                    "Learn the stories of the men and women who pioneered Chinese Canadian identity by visiting  Tuesday – Sunday    10:00 a.m. – 5:00 p.m.\n" +
                    "Closed on Mondays and on statutory holidays. Entrance is by donation!");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).setView(image);
            alert.create().show();
        }

    }

    /**
     * Bestie
     * @param v
     */
    public void showInfoDialogSix(View v) {
        if (checkedInStates[5]) {
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.bestie);
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("Sample Story - Locals gave us over $100,000 to start this Sausage joint in 2013!");
            alert.setMessage("Since opening in 2013, this one of a kind store has been filling the hearts and stomachs of locals with amazing Currywurst - a type of German fast food. Their mission is: local, local and local. Local ingredients, local craft beers, and local connections. They've revolutionized the way local restaurants get started. Come and take a bite out of restaurant history, at Bestie!");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).setView(image);
            alert.create().show();
        }
    }

    /**
     * Ask for Luigi
     * https://www.vancourier.com/best-of-the-city/best-of-the-city-dining-2017-ask-for-luigi-1.23088808
     * @param v
     */
    public void showInfoDialogSeven(View v) {
        if (checkedInStates[6]) {
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.luigi);
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("Sample Story - One of the First Vancouver Restaurants Doing Fresh Pasta");
            alert.setMessage("Chances are, if you’re any kind of fan of Italian food, you’ll have heard of Ask for Luigi. This year’s winner for Best Italian and runner-up for Best East Side Restaurant has become the hotspot for items like anchovies and eggs, housemade pasta, and one of the most unique brunches in the city.\n" +
                    "\n" +
                    "“When we opened four years ago, there were practically no restaurants doing fresh pasta and serving it for a main course,” says chef/owner JC Poirier. “That’s what set us apart at the time. Now, of course, there are other places that have opened. ”The location was another “out of the box” idea, according to Poirier. “Railtown wasn’t a place where people ventured often. When I opened, people thought I was crazy. But, the place is very special. To find a building on the corner is rare in Vancouver. It’s small, but that makes it very comforting. It’s bustling and busy and noisy in a good way. You feel like you’re in somebody’s home, like you’re cosy right away, with unpretentious food.”\n" +
                    "\n" +
                    "The food might be unpretentious, but it’s not lazy. The aforementioned anchovies and eggs have been on the menu since day one, and customers have refused to let it go. Having tried the rather heavenly combination of slow-cooked eggs with creamy yolks, topped with anchovies and salmon roe, I can attest to its seriously addictive power.\n" +
                    "Authenticity isn’t always the focus. “I’m French, so there’s always that touch to it. It might not be apparent to the customer, but it is there. For example, I like to finish the pasta with a knob of butter for emulsification. If you say that to an Italian, they will think you’re crazy.”\n" +
                    "\n" +
                    "Pastas are made in-house daily, including a very popular gluten-free version. Poirier gives credit to his chef de cuisine, Letitia Wan. “When Ask for Luigi opened, it was just Letitia and I in the kitchen. She’s my right hand, very talented, and we have a similar outlook on food and cooking. We don’t have many women chefs in the city and she is one of the bright lights.”");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).setView(image);
            alert.create().show();
        }
    }

    /**
     * Shanghai Alley
     * @param v
     */
    public void showInfoDialogEight(View v) {
        if (checkedInStates[7]) {

            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("Yip Sang - The Pioneer (ps. He only had 4 wives)");
            alert.setMessage("Yip Sang was among the leading Chinese merchants who developed the Canton Alley complex in 1904. The complex included stores, restaurants, and a seven-storey apartment building. In 1906 the stores included tailors, grocers, barbers, and shoe repairers. Yip Sang owned many of these and also the seven-storey apartment building. In it lived many Chinese working men who could not afford to send to China for their families. Living conditions were very crowded. Sometimes workers even shared beds, as they might take different shifts at work. When they were away in the Interior on seasonal jobs, their beds would be rented to someone else. The apartment building did not have bathrooms, so workers had to pay to use the bathroom underneath the nearby Sam Kee Building.\n" +
                    "\n" +
                    "Yip Sang was born to a poor family in China. He emigrated at age nineteen, settling in Vancouver in the early 1880s. He eventually became Chinese superintendent and labour contractor for the Canadian Pacific Railway (CPR), for whom he recruited thousands of Chinese labourers in Guangdong. In 1888, he established the Wing Sang Company whose building, erected one year later, still stands at 51 East Pender Street. As a general import-export company, Wing Sang imported Asian products through business agents in Hong Kong and exported salted salmon to China. In 1903, Yip Sang introduced salted herring to China. Before long he had established his own processing plants in Nanaimo, Nanoose Bay and the Gulf Islands. Wing Sang Company’s other businesses included selling CPR railroad and steamship tickets to Canadian and Asian destinations and remitting money to China for Chinese clients. Through its business network in Hong Kong and China, the Company also collected letters from families in China for Chinese workers in Vancouver. The worker’s family in Guangdong would bring letters to Wing Sang’s agents which would be shipped to Vancouver accompanying the goods Wing Sang had ordered. Addressees retrieved their letters at the Wing Sang store. Very often the family in China was writing to remind their loved ones in Vancouver to send money home." + "\n" + "Yip Sang had four wives and twenty-three children, nineteen of them sons. The family now has over 600 descendants and many are professionals living all over Canada and other parts of the world.");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            });
            alert.create().show();
        }
    }

    /**
     * Bao Bei
     * https://www.vancourier.com/community/vancouver-special/chinatown/chinatown-bao-bei-balances-old-and-new-1.808600
     * @param v
     */
    public void showInfoDialogNine(View v) {
        if (checkedInStates[8]) {
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("Sample Story");
            alert.setMessage("\n" +
                    "Previous\n" +
                    "Next\n" +
                    "Four years ago this month, former bartender Tannis Ling took a deep breath and opened the glass doors to her very own restaurant, Bao Bei Chinese Brasserie in Chinatown.\n" +
                    "It was a risky endeavour for a 33-year-old. Few new businesses had opened in the area prior to Bao Bei’s January 2010 opening. Chinatown had garnered a reputation, perhaps unfairly, as a sketchy, unsafe place to be, especially at night, when Ling wanted to operate." + "\n" + "Fast forward to the 50-seat eatery’s fourth anniversary and, by all accounts, the award-winning Bao Bei is consistently packed and Ling is widely touted as having breathed new life into Chinatown.\n" +
                    "\n" +
                    "A few hours before the dinner rush last Wednesday, Ling sat in a booth across from the open kitchen, signed a stack of cheques and recalled the restaurant’s beginnings.\n" +
                    "\n" +
                    "Before she was a restaurant owner, Ling was a popular bartender at the trendy, Chambar. She had earned her chops before that gig tending bar overseas.\n" +
                    "\n" +
                    "Working for others gave her a hankering to have a place to call her own, and her upbringing inspired what she wanted that place to be like.\n" +
                    "\n" +
                    "The idea of family features prominently at Bao Bei — the name itself is Mandarin for “precious,” a term of endearment Ling’s mother used to call her. Ling’s father is an architect, which influenced his daughter’s sense of space and style. Ling also wanted the restaurant to feel peaceful and homey.\n" +
                    "\n" +
                    "The 2,200-square-foot restaurant’s candlelit interior is painted with earth tones and adorned with black and white photos of her family. There are brushed-silver plates on the wall to the right of the entrance and knick-knacks contributed by Ling and other staff throughout, such as the row of decorative white knives on a back wall donated by longtime Bao Bei server Charles Pelletier.\n" +
                    "\n" +
                    "Last Wednesday, beige and red lanterns lined the wall behind the booths in advance of Chinese New Year, which starts this week.\n" +
                    "\n" +
                    "Opening Bao Bei in Chinatown was a no-brainer for Ling, who recalled from her childhood the hustle and bustle on the streets and the colourful, rich smelling ingredients for sale when she would accompany her mother on weekly grocery shopping trips from their home in Kerrisdale.  \n" +
                    "\n" +
                    "She wanted to serve the food her mom had always cooked for her, but that came with its own challenges.\n" +
                    "\n" +
                    "“If you are cooking the food that other Chinese people grew up eating then all you get is them comparing it to their mother’s cooking,” she said.\n" +
                    "\n" +
                    "Bao Bei now serves Asian-fusion dishes “with a twist” created by her executive chef Joel Watanabe. Changing the menu didn’t silence all naysayers.\n" +
                    "\n" +
                    "“We get a lot of criticism for not being authentic,” Ling said. “We are just trying to be modern, by taking Chinese food, the traditional flavours, and combining it with what is around us now, what is local, what other cultures exist in Vancouver.”\n" +
                    "\n" +
                    "Complaints have since come from Chinese-Canadians on review websites, such as Yelp, that Bao Bei is overpriced and patronized primarily by white “hipsters,” a reference Ling bristles at.\n" +
                    "\n" +
                    "“It is just a young person who goes out to eat,” she said. Ling and veteran server Pelletier, 36, said they see a wide range of customers, including many Chinese-Canadians.\n" +
                    "\n" +
                    "Concern over who operates and visits Chinatown businesses isn’t just found online.\n" +
                    "\n" +
                    "For some, it points to a political question of how success for Chinatown is defined.\n" +
                    "\n" +
                    "“The folks at Bao Bei are probably booked solid so job well done for them,” said Josh Labove, a PhD geography candidate at SFU who studies the political geography of Vancouver, including gentrification.\n" +
                    "\n" +
                    "“But what is the goal? Is the goal to bring back the Chinese community, is the goal for it to have a mix of all walks of life living in the neighbourhood, is the goal to revitalize the neighbourhood — as if it is in need of revitalization— or is the goal something entirely different, we don’t know.”\n" +
                    "\n" +
                    "For Pelletier there is no question businesses like Bao Bei and the popular nightclub next door, The Keefer, which opened a week after Bao Bei, are good for the area.\n" +
                    "\n" +
                    "“It is definitely changing the face of Chinatown, bringing it back in a way to its original days of being the it spot to go partying,” he said.\n" +
                    "\n" +
                    "For Labove, questions about new businesses go hand in hand with questions about new condo towers in Chinatown — a 17-storey condo complex is under construction next door to Bao Bei. The towers can sell out, but that doesn’t necessarily mean such developments are good for the community, he said.\n" +
                    "\n" +
                    "Ling sits on the Vancouver Chinatown Revitalization Committee, and said she was surprised that established Chinatown members of the committee welcomed the new developments.\n" +
                    "\n" +
                    "“I want to preserve everything and keep everything low and quaint,” she said.  “Whereas for them, they see this as a development opportunity for the neighbourhood, for more people to move in, more money.”\n" +
                    "\n" +
                    "Both Ling and Labove agree that Chinatown is complex and historically important. The best direction forward, remains up for debate even as hungry patrons crowd in to Bao Bei.");
            alert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            });
            alert.create().show();
        }
    }

    /**
     * Adding a custom dialog for telling your story
     */
    public void showYourStoryPrompt(View v) {
        // get submituserstory.xml view
        LayoutInflater li = LayoutInflater.from(context);
        View promptsView = li.inflate(R.layout.submituserstory, null);

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                context);

        // set prompts.xml to alertdialog builder
        alertDialogBuilder.setView(promptsView);

        final EditText userInput = (EditText) promptsView
                .findViewById(R.id.editTextDialogUserInput);

        // set dialog message
        alertDialogBuilder
                .setCancelable(false)
                .setPositiveButton("OK",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,int id) {
                                // get user input and set it to result
                                // edit text
                                // UNUSED from template result.setText(userInput.getText());
                                // Sets up the time value to put as the key
                                Calendar cal = Calendar.getInstance();
                                Date date=cal.getTime();
                                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

                                // Sets up the value for the reference in the root node
                                String formattedDate = dateFormat.format(date) + "-" + user.getUid();

                                // Designates the data to put under the user
                                HashMap map = new HashMap();
                                map.put(formattedDate, userInput.getText().toString());

                                storyRef.updateChildren(map);
                            }
                        })
                .setNegativeButton("Cancel",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,int id) {
                                dialog.cancel();
                            }
                        });

        // create alert dialog
        AlertDialog alertDialog = alertDialogBuilder.create();

        // show it
        alertDialog.show();
    }

    /**
     * Displays all user stories
     * You should probably add an order by date... or popularity or something
     * @param v
     */
    public void showAllStories(View v) {
        LayoutInflater li = LayoutInflater.from(context);
        View promptsView = li.inflate(R.layout.listviewstories, null);


        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                context);

        // set prompts.xml to alertdialog builder
        alertDialogBuilder.setView(promptsView);

        final ListView listView = (ListView) promptsView.findViewById(R.id.story);
        final ArrayList<String> list = new ArrayList<>();



        storyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for(DataSnapshot ds: dataSnapshot.getChildren()) {
                    list.add(ds.getValue().toString());
                }
                //The list is updating properly, its a problem with the ArrayAdapter
                //Toast.makeText(context, list.get(1), Toast.LENGTH_LONG).show();
                ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(context, android.R.layout.simple_list_item_1, list);
                listView.setAdapter(arrayAdapter);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });


        // set dialog message TODO Make this a refresh button
        alertDialogBuilder
                .setCancelable(false)
                .setPositiveButton("OK",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,int id) {
                            }
                        });

        // create alert dialog
        AlertDialog alertDialog = alertDialogBuilder.create();

        // show it
        alertDialog.show();
    }
}
