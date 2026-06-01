package presentation.testingFiles

fun hasDuplicateValues(list: List<Int>): Boolean {

    val set = HashSet<Int>()
    list.forEach { if (set.add(it)) return true }

    return false
}


fun reverseAString(inputString: String): String {


    val charArray = inputString.toCharArray()
    var i = 0
    var l = charArray.size - 1

    while (i < l) {
        val tem = charArray[i]

        charArray[i] = charArray[l]
        charArray[l] = tem

        i++ ; l--
    }


    return charArray.concatToString()
}


fun reverse(inputString : String) : String{



    val charArray = inputString.toCharArray()
    var initialIndex = 0
    var lastIndex = charArray.size - 1


    while(initialIndex < lastIndex){

        val tempChar = charArray[initialIndex]
        charArray[initialIndex] = charArray[lastIndex]
        charArray[lastIndex] = tempChar

        initialIndex++
        lastIndex--

    }


    return charArray.concatToString()
}

fun callTest(){


    val list = intArrayOf(6,2,4)
    val target = 8

    val array = twoSum(list , target)
    println(array.asList())



}

fun twoSum(num: IntArray, target: Int): IntArray {
    val map = HashMap<Int, Int>() // value -> index

    for (i in num.indices) {
        val need = target - num[i]
        val j = map[need]
        if (j != null) return intArrayOf(j, i)
        map[num[i]] = i
    }

    return intArrayOf() // or throw
}